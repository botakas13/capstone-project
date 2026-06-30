package com.ii.store.dao;

import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Category;
import com.ii.store.model.Product;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the {@link ProductDao} interface using vanilla JDBC.
 * Fully integrated with SLF4J logging framework and custom thread-safe Connection Pool.
 */
@Repository
public class ProductDaoImpl implements ProductDao {

    private static Logger logger = LoggerFactory.getLogger(ProductDaoImpl.class);

    /**
     * Retrieves a paginated list of products from the database.
     */
    @Override
    public List<Product> findPaginated(final int offset, final int limit) {
        String sql = "SELECT p.product_id, p.name, p.description, p.price, p.stock_quantity, " +
                "c.category_id, c.name AS category_name " +
                "FROM products p " +
                "JOIN product_categories c ON p.category_id = c.category_id " +
                "ORDER BY p.product_id LIMIT ? OFFSET ?";
        List<Product> products = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Category category = new Category(
                            resultSet.getLong("category_id"),
                            resultSet.getString("category_name")
                    );

                    products.add(new Product.Builder()
                            .id(resultSet.getLong("product_id"))
                            .name(resultSet.getString("name"))
                            .description(resultSet.getString("description"))
                            .price(resultSet.getDouble("price"))
                            .stockQuantity(resultSet.getInt("stock_quantity"))
                            .category(category)
                            .build());
                }
            }
        } catch (SQLException exc) {
            logger.error("Failed to retrieve paginated products. Offset: {}, limit: {}", offset, limit, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return products;
    }

    /**
     * Gets the total number of products available in the database.
     */
    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(product_id) FROM products";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException exc) {
            logger.error("Failed to calculate total products count", exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return 0;
    }

    /**
     * Inserts a new product into the database and updates its auto-generated ID.
     */
    @Override
    public boolean save(final Product product) {
        String sql = "INSERT INTO products (category_id, name, description, price, stock_quantity) VALUES (?, ?, ?, ?, ?)";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (product.getCategory() != null) {
                statement.setLong(1, product.getCategory().getId());
            } else {
                statement.setNull(1, java.sql.Types.BIGINT);
                logger.warn("Inserting a new product named '{}' with a null category link.", product.getName());
            }

            statement.setString(2, product.getName());
            statement.setString(3, product.getDescription());
            statement.setDouble(4, product.getPrice());
            statement.setInt(5, product.getStockQuantity());

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        product.setId(generatedKeys.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException exc) {
            logger.error("Failed to save product: {}", product.getName(), exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return false;
    }

    /**
     * Updates an existing product's details in the database.
     */
    @Override
    public boolean update(final Product product) {
        String sql = "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, stock_quantity = ? WHERE product_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (product.getCategory() != null) {
                statement.setLong(1, product.getCategory().getId());
            } else {
                statement.setNull(1, java.sql.Types.BIGINT);
                logger.warn("Updating product ID: {} with a null category reference.", product.getId());
            }
            statement.setString(2, product.getName());
            statement.setString(3, product.getDescription());
            statement.setDouble(4, product.getPrice());
            statement.setInt(5, product.getStockQuantity());
            statement.setLong(6, product.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException exc) {
            logger.error("Failed to update product with ID: {}", product.getId(), exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    /**
     * Deletes a product from the database by its unique identifier.
     */
    @Override
    public boolean delete(final Long id) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exc) {
            logger.error("Failed to delete product with ID: {}", id, exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return false;
    }

    /**
     * Finds a single product by its unique identifier.
     */
    @Override
    public Optional<Product> findById(final Long id) {
        String sql = "SELECT p.product_id, p.name, p.description, p.price, p.stock_quantity, " +
                "c.category_id, c.name AS category_name " +
                "FROM products p " +
                "JOIN product_categories c ON p.category_id = c.category_id " +
                "WHERE p.product_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Category category = new Category(
                            resultSet.getLong("category_id"),
                            resultSet.getString("category_name")
                    );
                    Product product = new Product.Builder()
                            .id(resultSet.getLong("product_id"))
                            .name(resultSet.getString("name"))
                            .description(resultSet.getString("description"))
                            .price(resultSet.getDouble("price"))
                            .stockQuantity(resultSet.getInt("stock_quantity"))
                            .category(category)
                            .build();

                    return Optional.of(product);
                }
            }
        } catch (SQLException exc) {
            logger.error("Error occurred while searching for product with ID: {}", id, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return Optional.empty();
    }
}
