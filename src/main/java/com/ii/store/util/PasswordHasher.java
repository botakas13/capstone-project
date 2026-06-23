package com.ii.store.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Service class responsible for secure password hashing and verification.
 * Utilizes the industry-standard BCrypt algorithm to ensure strong protection
 * against brute-force and rainbow table attacks.
 */
public class PasswordHasher {

    /**
     * Thread-safe instance of the BCrypt password encoder.
     * Automatically handles secure, random salting for each password.
     */
    private static final PasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * Hashes a plain-text password using the BCrypt adaptive hashing function.
     *
     * @param password the plain-text password to be securely hashed
     * @return the encoded password hash, including the automatically generated salt
     * @throws IllegalArgumentException if the provided password is null
     */
    public static String hashPassword(final String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        return encoder.encode(password);
    }

    /**
     * Verifies a plain-text password against an existing secure BCrypt hash.
     *
     * @param rawPassword     the unencrypted password provided during authentication
     * @param encodedPassword the securely hashed password retrieved from the database
     * @return true if the raw password matches the hashed password, false otherwise
     */
    public static boolean matchPassword(final String rawPassword, final String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}

