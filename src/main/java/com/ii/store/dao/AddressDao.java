package com.ii.store.dao;

import com.ii.store.model.Address;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) interface managing persistent customer shipping addresses.
 * Fully compliant with granular 3NF split fields.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface AddressDao {

    /**
     * Persists a new structured shipping address into the database.
     *
     * @param address the granular address entity to save
     * @return true if successfully saved, false otherwise
     */
    boolean save(final Address address);

    /**
     * Retrieves all saved shipping addresses for a specific customer.
     * Allows users to select from previous addresses during checkout.
     *
     * @param userId the unique identifier of the user
     * @return a list of addresses belonging to the user
     */
    List<Address> findByUserId(final Long userId);

    /**
     * Finds a specific address record by its unique primary key.
     *
     * @param contactId the unique primary key of the address record
     * @return an Optional containing the found address, or empty if not found
     */
    Optional<Address> findById(final Long contactId);
}
