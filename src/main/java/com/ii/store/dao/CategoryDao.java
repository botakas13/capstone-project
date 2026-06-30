package com.ii.store.dao;

import com.ii.store.model.Category;

import java.util.List;

/**
 * Data Access Object (DAO) interface for executing database operations
 * regarding the {@link Category} entity.
 */
public interface CategoryDao {

    /**
     * Retrieves all product categories recorded in the database.
     *
     * @return a {@link List} containing all available {@link Category} instances,
     *         or an empty list if no records are found.
     */
    List<Category> getAll();

    /**
     * Finds a specific product category by its unique identifier.
     *
     * @param id the unique integer identifier of the target category.
     * @return the matched {@link Category} instance mapped from the database row.
     */
    Category getById(final Long id);
}
