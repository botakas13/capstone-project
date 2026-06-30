package com.ii.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.ii.store.dao.AddressDao;
import com.ii.store.model.Address;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests verifying operational workflows, strict input data validation,
 * and persistence mapping routing rules inside AddressServiceImpl layer.
 */
@ExtendWith(MockitoExtension.class)
public class AddressServiceImplTest {

    @Mock
    private AddressDao addressDao;

    @InjectMocks
    private AddressServiceImpl addressService;

    private Address sampleAddress;

    /**
     * Set up stateful testing driving components and standard mock fields before each run.
     */
    @BeforeEach
    public void setUp() {
        sampleAddress = new Address();
        sampleAddress.setId(500L);
        sampleAddress.setUserId(1L);
        sampleAddress.setCity("Karaganda");
        sampleAddress.setStreet("Kazybek Bi");
        sampleAddress.setBuilding("42");
        sampleAddress.setPhone("+77771234567");
    }

    /**
     * Verifies that a structurally valid address payload successfully matches
     * business boundaries and passes routing commands down into the persistence layer.
     */
    @Test
    @DisplayName("addNewAddress: Should return true when all target fields pass validation rules")
    public void shouldAddNewAddressSuccessfully() {
        when(addressDao.save(sampleAddress)).thenReturn(true);

        boolean result = addressService.addNewAddress(sampleAddress);

        assertTrue(result, "Address integration routine must confirm success state true.");
        verify(addressDao, times(1)).save(sampleAddress);
    }

    /**
     * Verifies that processing blocks execution loops and outputs a false state
     * if the incoming tracking payload is completely null.
     */
    @Test
    @DisplayName("addNewAddress: Should return false immediately when address reference is null")
    public void shouldReturnFalseWhenAddressIsNull() {
        boolean result = addressService.addNewAddress(null);

        assertFalse(result, "Null context structures must stop validation cascades.");
        verifyNoInteractions(addressDao);
    }

    /**
     * Verifies defensive parameter screening flags invalid granular values
     * (empty city, missing streets, unassigned building numbers) and aborts queries.
     */
    @Test
    @DisplayName("addNewAddress: Should return false when core fields like city or street are missing")
    public void shouldReturnFalseWhenGranularFieldsAreEmpty() {
        sampleAddress.setCity("   ");
        assertFalse(addressService.addNewAddress(sampleAddress));

        sampleAddress.setCity("Karaganda");
        sampleAddress.setStreet("");
        assertFalse(addressService.addNewAddress(sampleAddress));

        sampleAddress.setStreet("Kazybek Bi");
        sampleAddress.setBuilding(null);
        assertFalse(addressService.addNewAddress(sampleAddress));

        verifyNoInteractions(addressDao);
    }

    /**
     * Verifies that administrative workflow controls reject address records
     * if the contact telephone string component is absent or empty.
     */
    @Test
    @DisplayName("addNewAddress: Should return false when phone metadata context is blank")
    public void shouldReturnFalseWhenPhoneIsMissing() {
        sampleAddress.setPhone("");

        boolean result = addressService.addNewAddress(sampleAddress);

        assertFalse(result, "Missing contact details must trigger a validation fault.");
        verifyNoInteractions(addressDao);
    }

    /**
     * Verifies that client retrieval sequences fetch historic customer shipping
     * records array listings matching user primary identifiers.
     */
    @Test
    @DisplayName("getAddressesByUserId: Should extract shipping location arrays matching user identifier")
    public void shouldReturnAddressesByUserId() {
        List<Address> expectedList = Arrays.asList(sampleAddress);
        when(addressDao.findByUserId(1L)).thenReturn(expectedList);

        List<Address> result = addressService.getAddressesByUserId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(addressDao, times(1)).findByUserId(1L);
    }

    /**
     * Verifies lookup pipelines route down to database managers and pull
     * structural single target nodes using distinct address tracking keys.
     */
    @Test
    @DisplayName("getAddressById: Should pull unique optional record matching primary search identity key")
    public void shouldFetchSingleAddressOptionalById() {
        when(addressDao.findById(500L)).thenReturn(Optional.of(sampleAddress));

        Optional<Address> result = addressService.getAddressById(500L);

        assertTrue(result.isPresent(), "Resulting wrapper instance cannot be empty.");
        assertEquals("Karaganda", result.get().getCity());
        verify(addressDao, times(1)).findById(500L);
    }
}

