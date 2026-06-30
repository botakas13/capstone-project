package com.ii.store.service;

import com.ii.store.dao.CartDaoImpl;
import com.ii.store.model.Cart;
import com.ii.store.util.ConnectionPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CartDaoImpl} part 1. Focuses on initialization,
 * testing of atomic mapping workflows, and implicit user cart allocation.
 */
class CartDaoImplTest {

    private CartDaoImpl cartDao;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;
    private MockedStatic<ConnectionPool> mockedConnectionPool;
    private ConnectionPool mockPoolInstance;

    /**
     * Sets up the testing environment before each test method execution.
     * Stubs static connectivity pipelines and maps primary database hooks.
     *
     * @throws SQLException if a database architecture setup fails
     */
    @BeforeEach
    void setUp() throws SQLException {
        cartDao = new CartDaoImpl();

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
     * Disposes the mock context allocation instance immediately.
     */
    @AfterEach
    void tearDown() {
        mockedConnectionPool.close();
    }

    /**
     * Verifies that {@link CartDaoImpl#findOrCreateCartByUserId(Long)} successfully returns
     * an existing shopping cart accompanied by populated nested table items.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findOrCreateCartByUserId_ShouldReturnExistingCartWithItems_WhenCartExists() throws SQLException {
        PreparedStatement mockItemsStmt = mock(PreparedStatement.class);
        ResultSet mockItemsRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(contains("SELECT cart_id"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("SELECT ci.cart_item_id"))).thenReturn(mockItemsStmt);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getLong("cart_id")).thenReturn(45L);

        when(mockItemsStmt.executeQuery()).thenReturn(mockItemsRs);
        when(mockItemsRs.next()).thenReturn(true, false);
        when(mockItemsRs.getLong("category_id")).thenReturn(1L);
        when(mockItemsRs.getString("category_name")).thenReturn("Food");
        when(mockItemsRs.getLong("product_id")).thenReturn(99L);
        when(mockItemsRs.getString("name")).thenReturn("Apple");
        when(mockItemsRs.getDouble("price")).thenReturn(1.50);
        when(mockItemsRs.getInt("stock_quantity")).thenReturn(100);
        when(mockItemsRs.getLong("cart_item_id")).thenReturn(501L);
        when(mockItemsRs.getInt("quantity")).thenReturn(3);

        Cart cart = cartDao.findOrCreateCartByUserId(10L);

        assertNotNull(cart);
        assertEquals(45L, cart.getId());
        assertEquals(10L, cart.getUserId());
        assertEquals(1, cart.getItems().size());
        assertEquals("Apple", cart.getItems().get(0).getProduct().getName());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link CartDaoImpl#findOrCreateCartByUserId(Long)} lazily spawns and registers
     * a brand new database target cart allocation whenever a select instruction yields empty.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findOrCreateCartByUserId_ShouldCreateAndReturnNewCart_WhenCartDoesNotExist() throws SQLException {
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);
        PreparedStatement mockItemsStmt = mock(PreparedStatement.class);
        ResultSet mockKeysRs = mock(ResultSet.class);
        ResultSet mockItemsRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(contains("SELECT cart_id"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("INSERT INTO carts"))).thenReturn(mockInsertStmt);
        when(mockConnection.prepareStatement(contains("SELECT ci.cart_item_id"))).thenReturn(mockItemsStmt);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false); // Корзины нет в базе

        when(mockInsertStmt.executeUpdate()).thenReturn(1);
        when(mockInsertStmt.getGeneratedKeys()).thenReturn(mockKeysRs);
        when(mockKeysRs.next()).thenReturn(true);
        when(mockKeysRs.getLong(1)).thenReturn(77L); // Сгенерированный id новой корзины

        when(mockItemsStmt.executeQuery()).thenReturn(mockItemsRs);
        when(mockItemsRs.next()).thenReturn(false); // Товаров нет

        Cart cart = cartDao.findOrCreateCartByUserId(20L);

        assertNotNull(cart);
        assertEquals(77L, cart.getId());
        assertTrue(cart.getItems().isEmpty());
        verify(mockInsertStmt).executeUpdate();
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    // --- ТЕСТЫ ДЛЯ МЕТОДА addItemToCart() ---

    /**
     * Verifies that {@link CartDaoImpl#addItemToCart(Long, Long, int)} performs an INSERT action
     * within transaction blocks when the specific product target does not exist inside the cart yet.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void addItemToCart_ShouldInsertNewItem_WhenProductNotAlreadyInCart() throws SQLException {
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(contains("SELECT cart_item_id"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("INSERT INTO cart_items"))).thenReturn(mockInsertStmt);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false); // Записи нет
        when(mockInsertStmt.executeUpdate()).thenReturn(1);

        boolean result = cartDao.addItemToCart(1L, 55L, 2);

        assertTrue(result);
        verify(mockConnection).setAutoCommit(false);
        verify(mockInsertStmt).executeUpdate();
        verify(mockConnection).commit();
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link CartDaoImpl#addItemToCart(Long, Long, int)} executes an UPDATE query
     * increments structural capacity units whenever matching product instances are located.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void addItemToCart_ShouldUpdateQuantity_WhenProductAlreadyExistsInCart() throws SQLException {
        PreparedStatement mockUpdateStmt = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(contains("SELECT cart_item_id"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("UPDATE cart_items"))).thenReturn(mockUpdateStmt);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getLong("cart_item_id")).thenReturn(900L);
        when(mockResultSet.getInt("quantity")).thenReturn(5);

        when(mockUpdateStmt.executeUpdate()).thenReturn(1);

        boolean result = cartDao.addItemToCart(1L, 55L, 3);

        assertTrue(result);
        verify(mockUpdateStmt).setInt(1, 8);
        verify(mockUpdateStmt).setLong(2, 900L);
        verify(mockConnection).commit();
    }

    /**
     * Verifies that {@link CartDaoImpl#addItemToCart(Long, Long, int)} shifts routing execution targets
     * toward structural DELETE operations if mutations shift combined item allocations down to zero.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void addItemToCart_ShouldDeleteItem_WhenResultingQuantityIsZeroOrNegative() throws SQLException {
        PreparedStatement mockDeleteStmt = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(contains("SELECT cart_item_id"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("DELETE FROM cart_items"))).thenReturn(mockDeleteStmt);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getLong("cart_item_id")).thenReturn(900L);
        when(mockResultSet.getInt("quantity")).thenReturn(2);

        when(mockDeleteStmt.executeUpdate()).thenReturn(1);

        boolean result = cartDao.addItemToCart(1L, 55L, -2);

        assertTrue(result);
        verify(mockDeleteStmt).setLong(1, 900L);
        verify(mockConnection).commit();
    }

    /**
     * Verifies that {@link CartDaoImpl#removeItemFromCart(Long)} returns true when
     * target primary item identity keys match rows slated for structural eviction.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void removeItemFromCart_ShouldReturnTrue_WhenDeletionSucceeds() throws SQLException {
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean result = cartDao.removeItemFromCart(123L);

        assertTrue(result);
        verify(mockStatement).setLong(1, 123L);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link CartDaoImpl#clearCart(Long)} returns true and correctly purges
     * nested operational relational table lines belonging to a customer's workspace definition.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void clearCart_ShouldReturnTrue_WhenCartIsPurged() throws SQLException {
        when(mockStatement.executeUpdate()).thenReturn(5); // Удалено 5 записей

        boolean result = cartDao.clearCart(1L);

        assertTrue(result);
        verify(mockStatement).setLong(1, 1L);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }
}

