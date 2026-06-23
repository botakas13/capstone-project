package com.ii.store.service;

import com.ii.store.model.Address;

import java.util.List;
import java.util.Optional;

/**
 * Service interface managing business logic operations for customer shipping addresses.
 * Provides validation rules and links persistent layout profiles.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface AddressService {

    /**
     * Registers and saves a new granular delivery address for a specific user.
     * Enforces internal validation parameters on mandatory fields.
     *
     * @param address the address entity populated from the web input form
     * @return true if the address passes validation and is successfully persisted, false otherwise
     */
    boolean addNewAddress(Address address);

    /**
     * Retrieves the complete list of shipping addresses saved by a target customer.
     *
     * @param userId the unique identifier of the user
     * @return a list of matching address rows, or an empty list if none exist
     */
    List<Address> getAddressesByUserId(Long userId);

    /**
     * Fetches a single unique address record based on its database primary key.
     *
     * @param id the contact_id primary key in the addresses table
     * @return an Optional container holding the found address entity
     */
    Optional<Address> getAddressById(Long id);
}
