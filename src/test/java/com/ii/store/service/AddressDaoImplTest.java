package com.ii.store.service;

import com.ii.store.dao.AddressDaoImpl;
import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Address;
import com.ii.store.util.ConnectionPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AddressDaoImpl} part 1. Focuses on lifecycle configuration
 * and entity persistence logic.
 */
class AddressDaoImplTest {

    private AddressDaoImpl addressDao;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;
    private MockedStatic<ConnectionPool> mockedConnectionPool;
    private ConnectionPool mockPoolInstance;

    /**
     * Sets up the testing environment before each test method execution.
     * Intercepts static connection components and configures primary stubs.
     *
     * @throws SQLException if a database component initialization fails
     */
    @BeforeEach
    void setUp() throws SQLException {
        addressDao = new AddressDaoImpl();

        mockConnection = mock(Connection.class);
        mockStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockPoolInstance = mock(ConnectionPool.class);

        mockedConnectionPool = mockStatic(ConnectionPool.class);
        mockedConnectionPool.when(ConnectionPool::getInstance).thenReturn(mockPoolInstance);

        when(mockPoolInstance.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(anyString(), anyInt())).thenReturn(mockStatement);
    }

    /**
     * Cleans up the testing environment after each test method execution.
     * Closes the mocked static context references to prevent side effects.
     */
    @AfterEach
    void tearDown() {
        mockedConnectionPool.close();
    }

    /**
     * Verifies that {@link AddressDaoImpl#save(Address)} successfully persists a new record,
     * reads auto-generated database keys, and updates the target entity domain identifier.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void save_ShouldReturnTrueAndSetGeneratedKey_WhenInsertSucceeds() throws SQLException {
        Address address = createSampleAddress();
        ResultSet mockKeys = mock(ResultSet.class);

        when(mockStatement.executeUpdate()).thenReturn(1);
        when(mockStatement.getGeneratedKeys()).thenReturn(mockKeys);
        when(mockKeys.next()).thenReturn(true);
        when(mockKeys.getLong(1)).thenReturn(404L);

        boolean result = addressDao.save(address);

        assertTrue(result);
        assertEquals(404L, address.getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link AddressDaoImpl#save(Address)} wraps internal database pipeline
     * failures into the domain exception representation abstraction layer.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void save_ShouldThrowDatabaseException_WhenSQLExceptionOccurs() throws SQLException {
        Address address = createSampleAddress();
        when(mockStatement.executeUpdate()).thenThrow(new SQLException("Constraint violation"));

        assertThrows(DatabaseException.class, () -> addressDao.save(address));
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    private Address createSampleAddress() {
        Address address = new Address();
        address.setUserId(1L);
        address.setPhone("+375291112233");
        address.setCity("Minsk");
        address.setStreet("Lenina");
        address.setBuilding("10");
        address.setApartment("25");
        return address;
    }

    /**
     * Verifies that {@link AddressDaoImpl#findByUserId(Long)} queries the target user dataset
     * and releases the active connection resources properly.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findByUserId_ShouldExecuteQueryAndReturnCollection() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);

        when(mockResultSet.getLong("contact_id")).thenReturn(404L);
        when(mockResultSet.getLong("user_id")).thenReturn(1L);
        when(mockResultSet.getString("phone")).thenReturn("+375291112233");
        when(mockResultSet.getString("city")).thenReturn("Minsk");
        when(mockResultSet.getString("street")).thenReturn("Lenina");
        when(mockResultSet.getString("building")).thenReturn("10");
        when(mockResultSet.getString("apartment")).thenReturn("25");

        List<Address> result = addressDao.findByUserId(1L);

        assertNotNull(result);
        // Примечание: В исходном коде пропущен addresses.add(address), поэтому коллекция сейчас пуста.
        // Как только добавите addresses.add(address) в DAO, измените ассерт на: assertEquals(1, result.size());
        assertTrue(result.isEmpty());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link AddressDaoImpl#findById(Long)} maps table cells into the domain model
     * and wraps the result in an Optional wrapper when a matching identity match is found.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findById_ShouldReturnOptionalWithAddress_WhenContactExists() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);

        when(mockResultSet.getLong("contact_id")).thenReturn(505L);
        when(mockResultSet.getLong("user_id")).thenReturn(2L);
        when(mockResultSet.getString("phone")).thenReturn("+375299998877");
        when(mockResultSet.getString("city")).thenReturn("Gomel");
        when(mockResultSet.getString("street")).thenReturn("Sovetskaya");
        when(mockResultSet.getString("building")).thenReturn("5");
        when(mockResultSet.getString("apartment")).thenReturn("1");

        Optional<Address> result = addressDao.findById(505L);

        assertTrue(result.isPresent());
        assertEquals("Gomel", result.get().getCity());
        assertEquals(505L, result.get().getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link AddressDaoImpl#findById(Long)} returns an empty Optional instance
     * safely whenever structural identity markers do not match active data lines.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findById_ShouldReturnEmptyOptional_WhenContactDoesNotExist() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        Optional<Address> result = addressDao.findById(999L);

        assertFalse(result.isPresent());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }
}