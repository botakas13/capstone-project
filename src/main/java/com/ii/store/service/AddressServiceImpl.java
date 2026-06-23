package com.ii.store.service;

import com.ii.store.dao.AddressDao;
import com.ii.store.model.Address;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation layer managing customer address mapping configurations.
 * Enforces business boundaries and phone verification parameters requested by the reviewer.
 */
@Service
public class AddressServiceImpl implements AddressService {

    private static final Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);
    private final AddressDao addressDao;

    /**
     * Dependency injection constructor for loading the database address accessor.
     *
     * @param addressDao the underlying address DAO bean
     */
    public AddressServiceImpl(final AddressDao addressDao) {
        this.addressDao = addressDao;
    }

    @Override
    public boolean addNewAddress(final Address address) {
        if (address == null) {
            logger.warn("Address registration rejected: Entity is null.");
            return false;
        }

        if (address.getCity() == null || address.getCity().trim().isEmpty() ||
                address.getStreet() == null || address.getStreet().trim().isEmpty() ||
                address.getBuilding() == null || address.getBuilding().trim().isEmpty()) {
            logger.error("Address registration failed: Granular fields (City, Street, Building) cannot be empty.");
            return false;
        }

        if (address.getPhone() == null || address.getPhone().trim().isEmpty()) {
            logger.error("Address registration failed: Contact phone number is completely mandatory.");
            return false;
        }

        logger.info("Business validation passed. Persisting a new address row for user ID: {}", address.getUserId());
        return addressDao.save(address);
    }

    @Override
    public List<Address> getAddressesByUserId(final Long userId) {
        logger.info("Business request: loading shipping locations history for customer ID: {}", userId);
        return addressDao.findByUserId(userId);
    }

    @Override
    public Optional<Address> getAddressById(final Long id) {
        logger.info("Business request: looking up single unique address with contact_id key: {}", id);
        return addressDao.findById(id);
    }
}
