package com.ii.store.service;


import com.ii.store.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

/**
 * Service interface managing business logic for user accounts.
 * Extends {@link UserDetailsService} to offload authentication to Spring Security.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface UserService extends UserDetailsService {

    /**
     * Registers a new customer into the system with automatic cryptographic salting.
     *
     * @param user the unsaved user entity containing plain-text password
     * @return true if the user was successfully registered, false otherwise
     */
    boolean registerUser(final User user);

    /**
     * Retrieves a user record by their unique username.
     *
     * @param username the target username to find
     * @return an Optional containing the found user, or empty if not found
     */
    Optional<User> getUserByUsername(final String username);

    /**
     * Toggles a user's active state to block or unblock them.
     * Required for ADMIN role business logic to manage fraudulent accounts.
     *
     * @param userId the unique identifier of the target user
     * @param block  true to lock the account, false to unlock
     * @return true if the status was successfully updated in the database
     */
    boolean toggleUserBlockStatus(final Long userId, final boolean block);

    List<User> getAllUsers();
}