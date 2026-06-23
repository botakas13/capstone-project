package com.ii.store.service;

import com.ii.store.dao.CartDao;
import com.ii.store.dao.OrderDao;
import com.ii.store.model.Cart;
import com.ii.store.model.Order;
import com.ii.store.model.OrderItem;
import com.ii.store.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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
        return orderDao.findByUserId(userId);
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
}
