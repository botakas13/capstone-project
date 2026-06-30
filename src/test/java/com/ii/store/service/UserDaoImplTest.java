package com.ii.store.service;

import com.ii.store.dao.UserDaoImpl;
import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Role;
import com.ii.store.model.User;
import com.ii.store.util.ConnectionPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserDaoImpl} covering positive, negative and edge cases.
 * Ensures the DAO layer complies with project requirements, including
 * transaction-like behavior validation and exception handling.
 */
@ExtendWith(MockitoExtension.class)
public class UserDaoImplTest {

    private UserDaoImpl userDao;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;
    private MockedStatic<ConnectionPool> mockedConnectionPool;
    private ConnectionPool mockPoolInstance;

    /**
     * Sets up the testing environment before each test method execution.
     * Initializes mocks for JDBC components and stubs the static ConnectionPool.
     *
     * @throws SQLException if a database access error occurs during setup stubbing
     */
    @BeforeEach
    public void setUp() throws SQLException {
        userDao = new UserDaoImpl();

        mockConnection = mock(Connection.class);
        mockStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockPoolInstance = mock(ConnectionPool.class);

        mockedConnectionPool = mockStatic(ConnectionPool.class);
        mockedConnectionPool.when(ConnectionPool::getInstance).thenReturn(mockPoolInstance);

        when(mockPoolInstance.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);
    }

    /**
     * Cleans up the testing environment after each test method execution.
     * Closes the static mock of the ConnectionPool to avoid state pollution.
     */
    @AfterEach
    public void tearDown() {
        mockedConnectionPool.close();
    }

    /**
     * Verifies that the {@link UserDaoImpl#save(User)} method returns true
     * and correctly releases the connection when the user insert operation is successful.
     *
     * @throws SQLException if a database access error occurs during test preparation
     */
    @Test
    public void save_ShouldReturnTrue_WhenInsertIsSuccessful() throws SQLException {
        User user = createValidUser();
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean result = userDao.save(user);

        assertTrue(result);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that the {@link UserDaoImpl#save(User)} method wraps any {@link SQLException}
     * into a custom {@link DatabaseException} and ensures the connection is released.
     *
     * @throws SQLException      if a database access error occurs during test preparation
     * @throws DatabaseException expected to be thrown when a database error occurs
     */
    @Test
    public void save_ShouldThrowDatabaseException_whenSQLExceptionOccurs() throws SQLException {
        User user = createValidUser();
        when(mockStatement.executeUpdate()).thenThrow(new SQLException("Database error"));

        assertThrows(DatabaseException.class, () -> userDao.save(user));
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link UserDaoImpl#findByUserName(String)} returns an {@link Optional}
     * containing the expected user when the record exists in the database.
     *
     * @throws SQLException if a database access error occurs during test preparation
     */
    @Test
    public void findByUserName_ShouldReturnUser_WhenUserExists() throws SQLException {
        String username = "userTom";
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);

        when(mockResultSet.getLong("user_id")).thenReturn(1L);
        when(mockResultSet.getString("username")).thenReturn(username);
        when(mockResultSet.getString("email")).thenReturn("user@example.com");
        when(mockResultSet.getString("password")).thenReturn("hashed_password");
        when(mockResultSet.getString("role")).thenReturn("CUSTOMER");
        when(mockResultSet.getBoolean("active")).thenReturn(true);
        when(mockResultSet.getString("language")).thenReturn("ru");

        Optional<User> result = userDao.findByUserName(username);

        assertTrue(result.isPresent());
        assertEquals(username, result.get().getUserName());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link UserDaoImpl#findByUserName(String)} returns an empty {@link Optional}
     * when the specified username does not exist in the database.
     *
     * @throws SQLException if a database access error occurs during test preparation
     */
    @Test
    public void findByUserName_ShouldReturnEmptyOptional_WhenUserDoesNotExist() throws SQLException {
        String username ="userNonExist";

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        Optional<User> result = userDao.findByUserName(username);

        assertFalse(result.isPresent());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link UserDaoImpl#updateActiveStatus(Long, boolean)} returns true
     * when the database row is successfully updated with the target status.
     *
     * @throws SQLException if a database access error occurs during test preparation
     */
    @Test
    public void updateActiveStatus_ShouldReturnTrue_WhenRowUpdated() throws SQLException {
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean result = userDao.updateActiveStatus(1L, false);

        assertTrue(result);
        verify(mockStatement).setBoolean(1, false);
        verify(mockStatement).setLong(2, 1L);
    }

    /**
     * Verifies that {@link UserDaoImpl#findAllUsers()} successfully retrieves and maps
     * all user records into a list when records are present in the database.
     *
     * @throws SQLException if a database access error occurs during test preparation
     */
    @Test
    void findAllUsers_ShouldReturnList_WhenUsersExist() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);

        when(mockResultSet.getLong("user_id")).thenReturn(5L);
        when(mockResultSet.getString("username")).thenReturn("admin");
        when(mockResultSet.getString("email")).thenReturn("admin@test.com");
        when(mockResultSet.getString("password")).thenReturn("pass");
        when(mockResultSet.getString("role")).thenReturn("ADMIN");
        when(mockResultSet.getBoolean("active")).thenReturn(true);
        when(mockResultSet.getString("language")).thenReturn("en");

        List<User> users = userDao.findAllUsers();

        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals(5L, users.get(0).getId());
    }


    /**
     * Helper method to generate a clean, valid User instance for testing.
     *
     * @return a populated {@link User} object with standard sample data
     */
    private User createValidUser() {
        return new User.Builder()
                .userName("ivan_ivanov")
                .email("ivan@mail.com")
                .password("secure_pass")
                .role(Role.CUSTOMER)
                .active(true)
                .language("ru")
                .build();
    }
}
