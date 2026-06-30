package com.ii.store.dao;

import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Category;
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
 * Production implementation of the {@link CategoryDao} using Spring JDBC Template
 * infrastructure to communicate with the relational data source.
 */
@Repository
public class CategoryDaoImpl implements CategoryDao {

    private static final Logger logger = LoggerFactory.getLogger(CategoryDaoImpl.class);

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Category> getAll() {
        String sql = "SELECT category_id, name FROm product_categories";
        List<Category> categories = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(new Category(
                            resultSet.getLong("category_id"),
                            resultSet.getString("name")
                    ));
                }
            }
        } catch (SQLException exc) {
            logger.error("Failed to retrieve product categories from database. SQL: {}", sql, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return categories;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getById(final Long id) {
        String sql = "SELECT category_id, name FROM product_categories WHERE category_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Category(
                            resultSet.getLong("category_id"),
                            resultSet.getString("name")
                    );
                }
            }
        } catch (SQLException exc) {
            logger.error("Failed to retrieve category by ID parameter: {}", id, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return null;
    }
}
