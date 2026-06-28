package com.ii.store.dao;

import com.ii.store.model.Order;
import com.ii.store.model.OrderItem;
import com.ii.store.model.OrderStatus;
import com.ii.store.model.Product;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla JDBC implementation of the {@link OrderDao} interface.
 * Ensures strict thread-safety through the custom {@link ConnectionPool}
 * and absolute security via {@link PreparedStatement}.
 */
@Repository
public class OrderDaoImpl implements OrderDao {
    private static final Logger logger = LoggerFactory.getLogger(OrderDaoImpl.class);

    /**
     * {@inheritDoc}
     * Executes atomicity via manual JDBC transaction management.
     */
    @Override
    public boolean save(final Order order) {
        String orderSql = "INSERT INTO orders (user_id, status, price_order) VALUES (?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_per_item) VALUES (?, ?, ?, ?)";

        Connection connection = ConnectionPool.getInstance().getConnection();

        try {
            connection.setAutoCommit(false); //// Вкл ручное управление транзакцией
            try (PreparedStatement orderStmt = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setLong(1, order.getUserId());
                orderStmt.setString(2, order.getStatus().name());
                orderStmt.setDouble(3, order.getTotalPrice());

                int affectedRows = orderStmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Creating order failed, no rows affected.");
                }

                try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        order.setId(generatedKeys.getLong(1));
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            try (PreparedStatement itemStmt = connection.prepareStatement(itemSql)) {
                for (OrderItem item : order.getItems()) {
                    itemStmt.setLong(1, order.getId());
                    itemStmt.setLong(2, item.getProduct().getId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setDouble(4, item.getPricePerItem());
                    itemStmt.addBatch(); // Исп пакетную вставку для скорости
                }
                itemStmt.executeBatch();
            }
            connection.commit();
            logger.info("Order with ID {} successfully placed transactionally.", order.getId());
            return true;

        } catch (SQLException exc) {
            try {
                if (connection != null) {
                    logger.warn("Transaction failed. Initiating database rollback...");
                    connection.rollback();
                }
            } catch (SQLException rollback) {
                logger.error("Critical error during database transaction rollback", rollback);
            }
            logger.error("Failed to save order  for user ID: {}", exc);
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException exc) {
                    logger.error("Failed to reset connection auto-commit state", exc);
                }
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Order> findByUserId(final Long userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order.Builder()
                            .id(resultSet.getLong("order_id"))
                            .userId(resultSet.getLong("user_id"))
                            .status(OrderStatus.valueOf(resultSet.getString("status")))
                            .totalPrice(resultSet.getDouble("price_order"))
                            .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                            .build();
                    orders.add(order);
                }
            }
        } catch (SQLException exc) {
            logger.error("Failed to retrieve order history for user ID: {}", userId, exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return orders;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        String itemsSql = "SELECT * FROM order_items WHERE order_id = ?";
//                "SELECT oi.*, p.price, p.product_id FROM order_items oi " +
//                "JOIN products p ON oi.product_id = p.product_id WHERE oi.order_id = ?";

        List<Order> orders = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Long orderId = resultSet.getLong("order_id");
                List<OrderItem> items = new ArrayList<>();

                try (PreparedStatement itemStmt = connection.prepareStatement(itemsSql)) {
                    itemStmt.setLong(1, orderId);
                    try (ResultSet itemResultSet = itemStmt.executeQuery()) {
                        while (itemResultSet.next()) {
                            Product product = new Product();
                            product.setId(itemResultSet.getLong("product_id"));
                            product.setPrice(itemResultSet.getDouble("price"));

                            OrderItem item = new OrderItem(
                                    itemResultSet.getLong("id"),
                                    orderId,
                                    product,
                                    itemResultSet.getInt("quantity"),
                                    itemResultSet.getDouble("price") // или актуальное имя поля цены в вашей таблице order_items
                            );
                            items.add(item);
                        }
                    }
                } catch (SQLException itemExc) {
                    // Если упали тут — пишем в лог, но цикл while продолжает работать!
                    logger.error("Error loading items for order ID: " + orderId, itemExc);
                }


                Order order = new Order.Builder()
                            .id(orderId)//resultSet.getLong("order_id")
                            .userId(resultSet.getLong("user_id"))
                            .status(OrderStatus.valueOf(resultSet.getString("status")))
                            .totalPrice(resultSet.getDouble("price_order"))
                            .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                            .items(items)
                            .build();
                    orders.add(order);
                }
            } catch(SQLException exc){
                logger.error("Failed to fetch all orders for admin monitoring", exc);
            } finally{
                if (connection != null) {
                    ConnectionPool.getInstance().releaseConnection(connection);
                }
            }
            return orders;
        }

        @Override
        public boolean updateStatus ( final Long orderId, String status){
            String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
            Connection connection = ConnectionPool.getInstance().getConnection();

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, status);
                statement.setLong(2, orderId);

                return statement.executeUpdate() > 0;
            } catch (SQLException exc) {
                logger.error("Failed to update status for order ID: {}", orderId, exc);
                return false;
            } finally {
                if (connection != null) {
                    ConnectionPool.getInstance().releaseConnection(connection);
                }
            }
        }

        /**
         * Extracts dense historical purchase logs matching the active customer credentials.
         * Maps fields directly into core Order and nested OrderItem entity domains via JDBC.
         *
         * @param userId the target customer account primary identity reference
         * @return a structured list containing full order headers and item rows lines
         */
        public List<Order> fetchCustomerOrderHistory ( final Long userId){
            String sql = "SELECT o.order_id, o.status, o.price_order, o.created_at, " +
                    "oi.order_item_id, oi.quantity, oi.price_at_purchase, " +
                    "p.product_id, p.price " +
                    "FROM orders o " +
                    "LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                    "LEFT JOIN products p ON oi.product_id = p.product_id " +
                    "WHERE o.user_id = ? " +
                    "ORDER BY o.created_at DESC";

            List<Order> ordersList = new ArrayList<>();
            Connection connection = ConnectionPool.getInstance().getConnection();

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setLong(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    Order currentOrder = null;

                    while (rs.next()) {
                        long orderId = rs.getLong("order_id");

                        // Map order header row
                        if (currentOrder == null || !currentOrder.getId().equals(orderId)) {
                            currentOrder = new Order();
                            currentOrder.setId(orderId);
                            currentOrder.setStatus(OrderStatus.valueOf(rs.getString("status")));
                            currentOrder.setTotalPrice(rs.getDouble("price_order"));

                            if (rs.getTimestamp("created_at") != null) {
                                currentOrder.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                            }

                            ordersList.add(currentOrder);
                        }

                        // Map nested order items using your active OrderItem entity class
                        long orderItemId = rs.getLong("order_item_id");
                        if (orderItemId > 0) {
                            Product product = new Product();
                            product.setId(rs.getLong("product_id"));
                            product.setPrice(rs.getDouble("price"));

                            OrderItem item = new OrderItem(
                                    orderItemId,
                                    orderId,
                                    product,
                                    rs.getInt("quantity"),
                                    rs.getDouble("price_at_purchase")
                            );

                            currentOrder.getItems().add(item);
                        }
                    }
                }
            } catch (SQLException exc) {
                logger.error("Failed to query historical transaction collections for User ID: {}", userId, exc);
            } finally {
                if (connection != null) {
                    ConnectionPool.getInstance().releaseConnection(connection);
                }
            }
            return ordersList;
        }
    }
