package com.ii.store.exception;

/**
 * Core runtime wrapper exception for handling data access layer data exceptions.
 * <p>
 * This exception encapsulates low-level checked standard {@link java.sql.SQLException}
 * occurrences within plain JDBC blocks, preserving clean architecture layering boundaries
 * across Controller, Service, and DAO layers.
 * </p>
 *
 * @author ii Clothing Team
 * @version 1.0
 */
public class DatabaseException extends RuntimeException{

    /**
     * Constructs a new DatabaseException with a specific contextual message
     * and the underlying cause exception for logging targets.
     *
     * @param cause   the original low-level exception thrown by the database engine driver
     */
    public DatabaseException(final Throwable cause) {
        super(cause);
    }
}
