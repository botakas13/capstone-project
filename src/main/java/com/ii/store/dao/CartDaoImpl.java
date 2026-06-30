package com.ii.store.dao;

import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Cart;
import com.ii.store.model.CartItem;
import com.ii.store.model.Category;
import com.ii.store.model.Product;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla JDBC implementation of the {@link CartDao} interface.
 * Manages atomic operations across 'carts' and 'cart_items' tables within the 9-table schema.
 *
 * @author ii_store_developer
 * @since 2026
 */
@Repository
public class CartDaoImpl implements CartDao {

    private static final Logger logger = LoggerFactory.getLogger(CartDaoImpl.class);

    /**
     * {@inheritDoc}
     * Atomic lookup that seamlessly creates a persistent cart row if a user logs in for the first time.
     */
    @Override
    public Cart findOrCreateCartByUserId(final Long userId) {
        String selectCartSql = "SELECT cart_id FROM carts WHERE user_id = ?";
        String insertCartSql = "INSERT INTO carts (user_id) VALUES (?)";
        String selectItemSql = "SELECT ci.cart_item_id, ci.quantity, p.product_id, p.name, p.description, p.price, p.stock_quantity, c.category_id, c.name AS category_name " +
                "FROM cart_items ci " +
                "JOIN products p ON ci.product_id = p.product_id " +
                "JOIN product_categories c ON p.category_id = c.category_id " +
                "WHERE ci.cart_id = ?";

        Connection connection = ConnectionPool.getInstance().getConnection();
        Cart cart = new Cart();
        cart.setUserId(userId);

        try {
            Long cartId = null;

            try (PreparedStatement selectCartStmt = connection.prepareStatement(selectCartSql)) {
                selectCartStmt.setLong(1, userId);
                try (ResultSet rs = selectCartStmt.executeQuery()) {
                    if (rs.next()) {
                        cartId = rs.getLong("cart_id");
                    }
                }
            }

            if (cartId == null) {
                try (PreparedStatement insertCartStmt = connection.prepareStatement(insertCartSql)) {
                    insertCartStmt.setLong(1, userId);
                    insertCartStmt.executeUpdate();
                    try (ResultSet generatedKeys = insertCartStmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            cartId = generatedKeys.getLong(1);
                            logger.info("Created a brand new persistent cart record with ID {} for user ID {}.", cartId, userId);
                        }
                    }
                }
            }

            cart.setId(cartId);

            if (cartId != null) {
                List<CartItem> items = new ArrayList<>();
                try (PreparedStatement selectItemsStmt = connection.prepareStatement(selectItemSql)) {
                    selectItemsStmt.setLong(1, cartId);
                    try (ResultSet rs = selectItemsStmt.executeQuery()) {
                        while (rs.next()) {
                            Category category = new Category(
                                    rs.getLong("category_id"),
                                    rs.getString("category_name")
                            );

                            Product product = new Product.Builder()
                                    .id(rs.getLong("product_id"))
                                    .name(rs.getString("name"))
                                    .description(rs.getString("description"))
                                    .price(rs.getDouble("price"))
                                    .stockQuantity(rs.getInt("stock_quantity"))
                                    .category(category)
                                    .build();

                            CartItem item = new CartItem(
                                    rs.getLong("cart_item_id"), // Используем cart_item_id с нижним подчеркиванием
                                    cartId,
                                    product,
                                    rs.getInt("quantity")
                            );
                            items.add(item);
                        }
                    }
                }
                cart.setItems(items);
            }
        } catch (SQLException exc) {
            logger.error("Critical error during findOrCreateCartByUserId mapping execution for user ID: {}", userId, exc);

            throw new DatabaseException(exc);

        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return cart;
    }

    @Override
    public boolean addItemToCart(final Long cartId, final Long productId, final int quantity) {
        String checkSql = "SELECT cart_item_id, quantity FROM cart_items WHERE cart_id = ? AND product_id = ?";
        String updateSql = "UPDATE cart_items SET quantity = ? WHERE cart_item_id = ?";
        String deleteSql = "DELETE FROM cart_items WHERE cart_item_id = ?";
        String insertSql = "INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (?, ?, ?)";

        Connection connection = ConnectionPool.getInstance().getConnection();
        boolean isOperationSuccessful = false;
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setLong(1, cartId);
                checkStmt.setLong(2, productId);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        Long cartItemId = rs.getLong("cart_item_id");
                        int currentQty = rs.getInt("quantity");
                        int newQuantity = currentQty + quantity;

                        if (newQuantity <= 0) {
                            try (PreparedStatement deleteStmt = connection.prepareStatement(deleteSql)) {
                                deleteStmt.setLong(1, cartItemId);
                                isOperationSuccessful = deleteStmt.executeUpdate() > 0;
                            }
                        } else {

                            try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                                updateStmt.setInt(1, currentQty + quantity);
                                updateStmt.setLong(2, cartItemId);
                                isOperationSuccessful = updateStmt.executeUpdate() > 0;
                            }
                        }
                    } else if (quantity > 0) {
                        try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                            insertStmt.setLong(1, cartId);
                            insertStmt.setLong(2, productId);
                            insertStmt.setInt(3, quantity);
                            isOperationSuccessful = insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }
            connection.commit();
        } catch (SQLException exc) {
            try {
                connection.rollback();
            } catch (SQLException rlbExc) {
                logger.error("Transaction recovery rollback execution failed", rlbExc);

                throw new DatabaseException(exc);
            }
            logger.error("Failed to add product ID {} to database cart table ID {}", productId, cartId, exc);
            isOperationSuccessful = false;
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return isOperationSuccessful;
    }

    @Override
    public boolean removeItemFromCart(final Long cartItemId) {
        String sql = "DELETE FROM cart_items WHERE cart_item_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartItemId);

            return statement.executeUpdate() > 0;
        } catch (SQLException exc) {
            logger.error("Failed to remove row from cart_items table with ID: {}", cartItemId, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    @Override
    public boolean clearCart(final Long cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartId);
            int rowDeleted = statement.executeUpdate();
            logger.info("Successfully purged shopping cart ID {}. Cleared {} rows inside database", cartId, rowDeleted);

            return true;
        } catch (SQLException exc) {
            logger.error("Failed to clear cart content for database cart ID: {}", cartId, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }
}
