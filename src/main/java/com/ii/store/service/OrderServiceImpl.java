package com.ii.store.service;

import com.ii.store.dao.CartDao;
import com.ii.store.dao.OrderDao;
import com.ii.store.dao.UserDaoImpl;
import com.ii.store.model.*;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation layer dictating transactional checkout business regulations.
 * Fully compliant with the 16-digit card validation and cart purge rules.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderDao orderDao;
    private final CartDao cartDao; // Внедряем для очистки таблиц корзины после оплаты

    public OrderServiceImpl(final OrderDao orderDao, final CartDao cartDao) {
        this.orderDao = orderDao;
        this.cartDao = cartDao;
    }

    @Override
    public boolean createFinalOrder(final Long userId, final Cart cart, final Long deliveryAddressId, final String cardNumber) {
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            logger.warn("Order placement rejected: Shopping cart for user ID {} is empty.", userId);
            return false;
        }

        if (cardNumber == null || !cardNumber.matches("^\\\\d{16}$")) {
            logger.error("Payment transaction failed: Card number format is invalid. Must be exactly 16 digits.");
            throw new IllegalArgumentException("Invalid credit cart format. Payment rejected.");
        }

        double finalTotalPrice = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        logger.info("Payment approved for amount: ${}. Simulating bank invoice authorization...", finalTotalPrice);

        Order order = new Order.Builder()
                .userId(userId)
                .status(OrderStatus.PAID) // После валидации карты заказ автоматически переходит в PAID
                .deliveryAddressId(deliveryAddressId)
                .totalPrice(finalTotalPrice)
                .build();
        List<OrderItem> orderItems = new ArrayList<>();
        cart.getItems().forEach(cartItem -> {
            OrderItem orderItem = new OrderItem(
                    null,
                    null,
                    cartItem.getProduct(),
                    cartItem.getQuantity(),
                    cartItem.getProduct().getPrice()
            );
            orderItems.add(orderItem);
        });
        order.setItems(orderItems);

        boolean isSaved = orderDao.save(order);

        if (isSaved) {
            logger.info("Order successfully persisted. Purging physical database cart table entries for cart ID: {}", cart.getId());
            cartDao.clearCart(cart.getId());
            return true;
        }
        return false;
    }


    @Override
    public List<Order> getOrderHistoryByuserId(final Long userId) {
        logger.info("Retrieving localized historical purchase streams for user ID: {}", userId);
        return orderDao.fetchCustomerOrderHistory(userId);
        // return orderDao.findByUserId(userId);
    }

    @Override
    public boolean requestProductReturn(final Long orderId) {
        logger.info("User requested return policy execution for finalized order tracking ID: {}", orderId);
        return orderDao.updateStatus(orderId, OrderStatus.RETURNED.name());

    }

    @Override
    public List<Order> getAllGlobalOrders() {
        logger.info("Administrative lookup triggered: extracting all system transaction orders.");
        return orderDao.findAll();
    }


    @Override
    public boolean processOrderPayment(final Long userId, final Long cartId,
                                       final String phone, final String city,
                                       final String street, final String building,
                                       final double totalSum) {

        String insertAddressSql = "INSERT INTO addresses (user_id, phone, city, street, building) VALUES (?, ?, ?, ?, ?)";
        String insertPaymentSql = "INSERT INTO payments (transaction_id, amount, status) VALUES (?, ?, 'COMPLETED')";
        String insertOrderSql = "INSERT INTO orders (user_id, status, delivery_address_id, price_order, payment_id) VALUES (?, 'PENDING', ?, ?, ?)";
        String fetchCartItemsSql = "SELECT ci.product_id, ci.quantity, p.price, p.stock_quantity FROM cart_items ci JOIN products p ON ci.product_id = p.product_id WHERE ci.cart_id = ?";
        String insertOrderItemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE products SET stock_quantity = ? WHERE product_id = ?";
        String clearCartSql = "DELETE FROM cart_items WHERE cart_id = ?";

        Connection connection = ConnectionPool.getInstance().getConnection();
        boolean success = false;

        try {
            connection.setAutoCommit(false); // Compliance requirement: manual transaction boundary block matching

            // Step 1: Save target shipping address records context
            long addressId;
            try (PreparedStatement addrStmt = connection.prepareStatement(insertAddressSql, Statement.RETURN_GENERATED_KEYS)) {
                addrStmt.setLong(1, userId);
                addrStmt.setString(2, phone);
                addrStmt.setString(3, city);
                addrStmt.setString(4, street);
                addrStmt.setString(5, building);
                addrStmt.executeUpdate();
                try (ResultSet rs = addrStmt.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Address generation key failure.");
                    addressId = rs.getLong(1);
                }
            }

            // Step 2: Spin unique operational key and commit payment records tracking logs
            long paymentId;
            String mockTxId = "TX-" + System.currentTimeMillis() + "-" + userId;
            try (PreparedStatement payStmt = connection.prepareStatement(insertPaymentSql, Statement.RETURN_GENERATED_KEYS)) {
                payStmt.setString(1, mockTxId);
                payStmt.setDouble(2, totalSum);
                payStmt.executeUpdate();
                try (ResultSet rs = payStmt.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Payment token generation key failure.");
                    paymentId = rs.getLong(1);
                }
            }

            // Step 3: Instantiate core historical order head records entries
            long orderId;
            try (PreparedStatement ordStmt = connection.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                ordStmt.setLong(1, userId);
                ordStmt.setLong(2, addressId);
                ordStmt.setDouble(3, totalSum);
                ordStmt.setLong(4, paymentId);
                ordStmt.executeUpdate();
                try (ResultSet rs = ordStmt.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Order key allocation failure.");
                    orderId = rs.getLong(1);
                }
            }

            // Step 4: Extract items and assert boundaries against warehouse inventory metrics
            try (PreparedStatement fetchItemsStmt = connection.prepareStatement(fetchCartItemsSql)) {
                fetchItemsStmt.setLong(1, cartId);
                try (ResultSet cartRs = fetchItemsStmt.executeQuery()) {
                    while (cartRs.next()) {
                        long prodId = cartRs.getLong("product_id");
                        int purchaseQty = cartRs.getInt("quantity");
                        double priceAtPurchase = cartRs.getDouble("price");
                        int stockQty = cartRs.getInt("stock_quantity");

                        // Business rule matching boundary protection: block purchase if item stock drops below requirements
                        if (stockQty < purchaseQty) {
                            throw new SQLException("Insufficient warehouse stock allocations for Product ID: " + prodId);
                        }

                        // Step 4A: Map items safely into historical line item logs
                        try (PreparedStatement itemInstStmt = connection.prepareStatement(insertOrderItemSql)) {
                            itemInstStmt.setLong(1, orderId);
                            itemInstStmt.setLong(2, prodId);
                            itemInstStmt.setInt(3, purchaseQty);
                            itemInstStmt.setDouble(4, priceAtPurchase);
                            itemInstStmt.executeUpdate();
                        }

                        // Step 4B: Re-adjust physical stock values inside catalog layers
                        try (PreparedStatement stockUpdStmt = connection.prepareStatement(updateStockSql)) {
                            stockUpdStmt.setInt(1, stockQty - purchaseQty);
                            stockUpdStmt.setLong(2, prodId);
                            stockUpdStmt.executeUpdate();
                        }
                    }
                }
            }

            // Step 5: Flush volatile active basket states
            try (PreparedStatement flushStmt = connection.prepareStatement(clearCartSql)) {
                flushStmt.setLong(1, cartId);
                flushStmt.executeUpdate();
            }

            connection.commit(); // Structural transaction context flush committed to schemas
            success = true;

        } catch (SQLException exc) {
            try {
                connection.rollback(); // Safe automated manual recovery context routing triggers
            } catch (SQLException rlbExc) {
                logger.error("Relational transaction fallback recovery failure context lost", rlbExc);
            }
            logger.error("Critical order checkout workflow termination detected for User ID: {}", userId, exc);
            success = false;
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return success;
    }
}
