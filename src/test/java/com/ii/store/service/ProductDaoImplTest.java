package com.ii.store.service;

import com.ii.store.dao.ProductDaoImpl;
import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Category;
import com.ii.store.model.Product;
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
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ProductDaoImpl} covering pagination, CRUD operations,
 * boundary limits, exceptions, and resource release validation.
 */
public class ProductDaoImplTest {

    private ProductDaoImpl productDao;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;
    private MockedStatic<ConnectionPool> mockedConnectionPool;
    private ConnectionPool mockPoolInstance;

    /**
     * Sets up the testing environment before each test method execution.
     * Mocks the static ConnectionPool and standard JDBC components.
     *
     * @throws SQLException if a database access error occurs during setup
     */
    @BeforeEach
    void setUp() throws SQLException {
        productDao = new ProductDaoImpl();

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
     * Closes the mocked static reference to prevent state bleeding between tests.
     */
    @AfterEach
    void tearDown() {
        mockedConnectionPool.close();
    }

    /**
     * Verifies that {@link ProductDaoImpl#findPaginated(int, int)} fetches, maps,
     * and returns a populated list of products when valid parameters are supplied.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void findPaginated_ShouldReturnProducts_WhenRecordsExist() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);

        when(mockResultSet.getLong("category_id")).thenReturn(10L);
        when(mockResultSet.getString("category_name")).thenReturn("Electronics");
        when(mockResultSet.getLong("product_id")).thenReturn(100L);
        when(mockResultSet.getString("name")).thenReturn("Smartphone");
        when(mockResultSet.getString("description")).thenReturn("Flagship model");
        when(mockResultSet.getDouble("price")).thenReturn(999.99);
        when(mockResultSet.getInt("stock_quantity")).thenReturn(50);

        List<Product> result = productDao.findPaginated(0, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Smartphone", result.get(0).getName());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#findPaginated(int, int)} wraps an internal
     * {@link SQLException} into a {@link DatabaseException} and releases the connection.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void findPaginated_ShouldThrowDatabaseException_WhenSQLExceptionOccurs() throws SQLException {
        when(mockStatement.executeQuery()).thenThrow(new SQLException("Query failed"));

        assertThrows(DatabaseException.class, () -> productDao.findPaginated(0, 1));
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#getTotalCount()} returns the correct integer count
     * accumulated by the aggregate database function.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void getTotalCount_ShouldReturnCorrectCount_WhenCalled() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(42);

        int count = productDao.getTotalCount();

        assertEquals(42, count);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#save(Product)} successfully inserts a product,
     * processes generated keys, and sets the newly created ID on the target entity.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void save_ShouldReturnTrueAndSetId_WhenInsertIsSuccessful() throws SQLException {
        Product product = createValidProduct();
        ResultSet mockKeys = mock(ResultSet.class);

        when(mockStatement.executeUpdate()).thenReturn(1);
        when(mockStatement.getGeneratedKeys()).thenReturn(mockKeys);
        when(mockKeys.next()).thenReturn(true);
        when(mockKeys.getLong(1)).thenReturn(777L);

        boolean isSaved = productDao.save(product);

        assertTrue(isSaved);
        assertEquals(777L, product.getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#save(Product)} handles edge cases where the product
     * category link is null, executing without throwing NullPointerException.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void save_ShouldHandleNullCategory_WhenProductHasNoCategory() throws SQLException {
        Product product = createValidProduct();
        product.setCategory(null);
        ResultSet mockKeys = mock(ResultSet.class);

        when(mockStatement.executeUpdate()).thenReturn(1);
        when(mockStatement.getGeneratedKeys()).thenReturn(mockKeys);
        when(mockKeys.next()).thenReturn(true);
        when(mockKeys.getLong(1)).thenReturn(888L);

        boolean isSaved = productDao.save(product);

        assertTrue(isSaved);
        verify(mockStatement).setNull(1, java.sql.Types.BIGINT);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#update(Product)} returns true when the target row
     * inside the database table matches the product ID and is updated.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void update_ShouldReturnTrue_WhenRowIsUpdated() throws SQLException {
        Product product = createValidProduct();
        product.setId(100L);
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean isUpdated = productDao.update(product);

        assertTrue(isUpdated);
        verify(mockStatement).setLong(6, 100L);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#delete(Long)} returns true when a product row
     * is matched and deleted, and verifies safe execution when an exception occurs.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void delete_ShouldReturnTrue_WhenDeletionSucceeds() throws SQLException {
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean isDeleted = productDao.delete(1L);

        assertTrue(isDeleted);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#delete(Long)} returns false and intercepts the
     * exception safely without propagating or wrapping it according to the method signature.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void delete_ShouldReturnFalse_WhenSQLExceptionIsCaught() throws SQLException {
        when(mockStatement.executeUpdate()).thenThrow(new SQLException("Delete restriction"));

        boolean isDeleted = productDao.delete(1L);

        assertFalse(isDeleted);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#findById(Long)} maps and wraps the resulting record
     * into an Optional when the identifier matches an existing record.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void findById_ShouldReturnOptionalWithProduct_WhenProductExists() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);

        when(mockResultSet.getLong("category_id")).thenReturn(10L);
        when(mockResultSet.getString("category_name")).thenReturn("Books");
        when(mockResultSet.getBigDecimal("product_id")).thenReturn(null);
        when(mockResultSet.getLong("product_id")).thenReturn(55L);
        when(mockResultSet.getString("name")).thenReturn("Java Guide");
        when(mockResultSet.getString("description")).thenReturn("Complete reference");
        when(mockResultSet.getDouble("price")).thenReturn(49.99);
        when(mockResultSet.getInt("stock_quantity")).thenReturn(120);

        Optional<Product>  result = productDao.findById(55L);

        assertTrue(result.isPresent());
        assertEquals("Java Guide", result.get().getName());
        assertEquals(55L, result.get().getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link ProductDaoImpl#findById(Long)} returns an empty
     Optional wrapper* when the provided identifier does not map to any database table rows.
     *
     * @throws SQLException if a database access error occurs during mocking
     */
    @Test
    void findById_ShouldReturnEmptyOptional_WhenProductDoesNotExist() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        Optional<Product>  result = productDao.findById(55L);

        assertFalse(result.isPresent());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Helper method to generate a clean, valid Product instance for testing.
     *
     * @return a populated {@link Product} object with sample properties
     */
    private Product createValidProduct() {
        Category category = new Category(10L, "Test Category");
        return new Product.Builder()
                .name("Test Product")
                .description("Sample description")
                .price(19.99).stockQuantity(10)
                .category(category)
                .build();
    }
}

