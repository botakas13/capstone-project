package com.ii.store.dao;

import com.ii.store.model.Order;
import com.ii.store.model.OrderItem;
import com.ii.store.model.OrderStatus;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla JDBC implementation of the {@link OrderDao} interface.
 * Ensures strict thread-safety through the custom {@link ConnectionPool}
 * and absolute security via {@link PreparedStatement}.
 */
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
            logger.error("Failed to retrive order history for user ID: {}", userId, exc);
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
        List<Order> orders = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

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
        } catch (SQLException exc) {
            logger.error("Failed to fetch all orders for admin monitoring", exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return orders;
    }

    @Override
    public boolean updateStatus(final Long orderId, String status) {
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
}
