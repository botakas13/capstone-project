package com.ii.store.dao;

import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Role;
import com.ii.store.model.User;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the {@link UserDao} interface using vanilla JDBC.
 * Fully compliant with SLF4J logging and thread-safe custom connection pool management.
 */
@Repository
public class UserDaoImpl implements UserDao {

    private static Logger logger = LoggerFactory.getLogger(UserDaoImpl.class);

    /**
     * Persists a new user record into the database.
     */
    @Override
    public boolean save(final User user) {
        String sql = "INSERT INTO users (username, email, password, role, active, language) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUserName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole().name());   // Сохраняем "CUSTOMER" или "ADMIN"
            statement.setBoolean(5, user.isActive());        // Сохраняем true (активен)
            statement.setString(6, user.getLanguage());

            return statement.executeUpdate() > 0;
        } catch (SQLException exc) {
            logger.error("Failed to save user with username: {}", user.getUserName(), exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) { //гарантированный возврат соединения в кастомный пул
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    /**
     * Retrieves a user record by username for authentication verification using Optional.
     */
    @Override
    public Optional<User> findByUserName(final String userName) {
        String sql = "SELECT user_id, username, email, password, role, active, language FROM users WHERE username = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = new User.Builder()
                            .id(resultSet.getLong("user_id"))
                            .userName(resultSet.getString("username"))
                            .email(resultSet.getString("email"))
                            .password(resultSet.getString("password"))
                            .role(Role.valueOf(resultSet.getString("role"))) // Парс строку обратно в Enum
                            .active(resultSet.getBoolean("active"))
                            .language(resultSet.getBoolean("active") ? resultSet.getString("language") : "en")
                            .build();
                    return Optional.of(user);
                }
            }
        } catch (SQLException exc) {
            logger.error("Error occurred while searching for username: {}", userName, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return Optional.empty();
    }

    /**
     * Updates the active status column for a specific user in the database.
     * Used by the ADMIN role to perform lock or unlock operations.
     *
     * @param userId the unique identifier of the target user
     * @param active the target boolean status to set (true for active, false for blocked)
     * @return true if the database row was successfully updated, false otherwise
     */
    @Override
    public boolean updateActiveStatus(final Long userId, final boolean active) {
        String sql = "UPDATE users SET active = ? WHERE user_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, active);
            statement.setLong(2, userId);

            boolean isUpdated = statement.executeUpdate() > 0;
            if (isUpdated) {
                logger.info("Database successfully update active status to {} for user ID: {}", active, userId);
            }
            return isUpdated;
        } catch (SQLException exc) {
            logger.error("Failed to execute updateActiveStatus query for user ID: {}", userId, exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<User> findAllUsers() {
        String sql = "SELECT user_id, username, email, password, role, active, language FROM users ORDER BY user_id ASC";
        List<User> users = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                User user = new User.Builder()
                        .id(resultSet.getLong("user_id"))
                        .userName(resultSet.getString("username"))
                        .email(resultSet.getString("email"))
                        .password(resultSet.getString("password"))
                        .role(Role.valueOf(resultSet.getString("role")))
                        .active(resultSet.getBoolean("active"))
                        .language(resultSet.getString("language"))
                        .build();
                users.add(user);
            }
            logger.info("Successfully retrieved {} users fro the database.", users.size());
        } catch (SQLException exc) {
            logger.error("Failed to fetch al users for administrative monitor", exc);

            throw new DatabaseException(exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return users;
    }
}
