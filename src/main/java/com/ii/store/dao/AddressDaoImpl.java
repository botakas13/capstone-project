package com.ii.store.dao;

import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Address;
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
import java.util.Optional;

/**
 * Vanilla JDBC implementation of the {@link AddressDao} interface.
 * Securely handles split granular address structures and maps generated primary keys.
 */
@Repository
public class AddressDaoImpl implements AddressDao {

    private static Logger logger = LoggerFactory.getLogger(AddressDaoImpl.class);

    @Override
    public boolean save(final Address address) {
        String sql = "INSERT INTO addresses (user_id, phone, city, street, building, apartment) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, address.getUserId());
            statement.setString(2, address.getPhone());
            statement.setString(3, address.getCity());
            statement.setString(4, address.getStreet());
            statement.setString(5, address.getBuilding());
            statement.setString(6, address.getApartment());

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        address.setId(generatedKeys.getLong(1));
                    }
                }
                logger.info("Successfully persisted a new address row with contact_id: {} for user: {}", address.getId(), address.getUserId());
                return true;
            }
        } catch (SQLException exc) {
            logger.error("Failed to execute save query for address of user ID: {}", address.getUserId(), exc);

            throw new DatabaseException(exc);

        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return false;
    }

    @Override
    public List<Address> findByUserId(final Long userId) {
        String sql = "SELECT contact_id, user_id, phone, city, street, building, apartment FROM addresses WHERE user_id = ?";
        List<Address> addresses = new ArrayList<>();
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Address address = new Address(
                            resultSet.getLong("contact_id"),
                            resultSet.getLong("user_id"),
                            resultSet.getString("phone"),
                            resultSet.getString("city"),
                            resultSet.getString("street"),
                            resultSet.getString("building"),
                            resultSet.getString("apartment")
                    );
                    addresses.add(address);
                }
            }
        } catch (SQLException exc) {
            logger.error("Failed to fetch address history for user ID: {}", userId, exc);

            throw new DatabaseException(exc);

        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return addresses;
    }

    @Override
    public Optional<Address> findById(final Long contactId) {
        String sql = "SELECT contact_id, user_id, phone, city, street, building, apartment FROM addresses WHERE contact_id = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, contactId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Address address = new Address(
                            resultSet.getLong("contact_id"),
                            resultSet.getLong("user_id"),
                            resultSet.getString("phone"),
                            resultSet.getString("city"),
                            resultSet.getString("street"),
                            resultSet.getString("building"),
                            resultSet.getString("apartment")
                    );
                    return Optional.of(address);
                }
            }
        } catch (SQLException exc) {
            logger.error("Error occurred while searching for address with contact_id: {}", contactId, exc);

            throw new DatabaseException(exc);

        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
        return Optional.empty();
    }
}
