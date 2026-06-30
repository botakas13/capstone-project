package com.ii.store.exception;

/**
 * Exception thrown when a blocked user attempts to authenticate or perform
 * actions restricted by administrative status controls.
 * <p>
 * Checked by the security or controller layer to intercept authorization sessions
 * and return user-friendly localized error alerts on the interface.
 * </p>
 *
 * @author ii Clothing Team
 * @version 1.0
 */
public class UserBlockedException extends RuntimeException {

    /**
     * Constructs a new UserBlockedException with the specified detail message.
     *
     * @param message the detail message explaining the restriction details
     */
    public UserBlockedException(final String message) {
        super(message);
    }
}
