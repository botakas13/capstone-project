package com.ii.store.exception;

/**
 * Exception thrown when a requested product cannot be found in the catalog database.
 * <p>
 * This is a runtime exception used primarily by the service layer to signal
 * that an operation failed due to a missing or deleted product entity.
 * </p>
 *
 * @author ii Clothing Team
 * @version 1.0
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * Constructs a new ProductNotFoundException with the specified detail message.
     *
     * @param message the detail message explaining why the product was not found
     */
    public ProductNotFoundException(final String message) {
        super(message);
    }
}
