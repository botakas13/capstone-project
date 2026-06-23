package com.ii.store.dao;

import com.ii.store.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface defining database operations for User entity.
 */
public interface UserDao {
    /**
     * Persists a new user record into the database.
     *
     * @param user the user details to be saved
     * @return true if the execution succeeded, false otherwise
     */
    boolean save(final User user);

    /**
     * Retrieves a user record by username for authentication verification.
     *
     * @param userName the unique username search criteria
     * @return an Optional containing the populated User instance, or an empty Optional if not found
     */
    Optional<User> findByUserName(final String userName);

    /**
     * Updates the active status of a user in the database.
     *
     * @param userId the unique identifier of the target user
     * @param active true to enable the account, false to disable/block
     * @return true if the record was successfully updated, false otherwise
     */
    boolean updateActiveStatus(final Long userId, final boolean active);

    /**
     * Retrieves all registered users from the database.
     * Used by ADMIN role for oversight and management.
     *
     * @return a list of all users
     */
    List<User> findAllUsers();
}
