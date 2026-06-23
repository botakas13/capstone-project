package com.ii.store.dao;

import com.ii.store.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) interface for managing {@link Product} entities.
 * Defines standard CRUD operations and pagination for products.
 */
public interface ProductDao {

    /**
     * Retrieves a specific page of products based on pagination parameters.
     *
     * @param offset the number of rows to skip
     * @param limit  the maximum number of rows to return
     * @return a list of products matching the criteria
     */
    List<Product> findPaginated(final int offset, final int limit);

    /**
     * Calculates the total number of products stored in the database.
     *
     * @return the total count of products
     */
    int getTotalCount();

    /**
     * Saves a new product entity into the database.
     *
     * @param product the product details to insert
     * @return true if the product was successfully saved, false otherwise
     */
    boolean save(final Product product);

    /**
     * Updates an existing product's information in the database.
     *
     * @param product the product entity containing updated data
     * @return true if the update was successful, false otherwise
     */
    boolean update(final Product product);

    /**
     * Removes a product from the database using its unique identifier.
     *
     * @param id the unique ID of the product to delete
     * @return true if the product was successfully deleted, false otherwise
     */
    boolean delete(final Long id);

    /**
     * Retrieves a single product by its unique identifier.
     *
     * @param id the unique ID of the product to search for
     * @return an Optional containing the found product, or an empty Optional if no product exists
     */
    Optional<Product> findById(final Long id);
}
