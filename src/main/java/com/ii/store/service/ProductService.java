package com.ii.store.service;

import com.ii.store.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Service interface defining business logic operations for Product management,
 * including paginated catalog retrieval and total item counting.
 */
public interface ProductService {
    /**
     * Retrieves a specific page of products converted into a transfer list.
     *
     * @param page the current page number requested by the client (1-based)
     * @param size the maximum amount of products to display per page
     * @return a list of products tailored for the requested catalog page
     */
    List<Product> getCatalogPage(final int page, final int size);

    /**
     * Calculates the total number of product pages available based on the page size.
     *
     * @param size the number of items displayed on a single page
     * @return the calculated total number of available pages
     */
    int getTotalPages(final int size);

    /**
     * Finds a single product entity by its unique identifier wrapper.
     *
     * @param id the unique ID of the product
     * @return an Optional containing the found product, or empty if not found
     */
    Optional<Product> getProductById(final Long id);

    /**
     * Persists a new product into the catalog storage system.
     * Validates the input state before delegating execution to the data access layer.
     *
     * @param product the transient product entity to be newly created, must not be null
     */
    void save(Product product);

    /**
     * Updates an existing catalog item with fresh details and values.
     * Replaces database row fields matched by the unique product identity.
     *
     * @param product the detached product entity containing mutated fields and a valid ID
     */
    void update(Product product); // понадобится для редактирования

    /**
     * Permanently removes a targeted product entity from the persistent repository.
     * Operates safely by ignoring negative or null numerical identifiers.
     *
     * @param id the unique primary key identifier of the product earmarked for deletion
     */
    void deleteById(Long id);
}
