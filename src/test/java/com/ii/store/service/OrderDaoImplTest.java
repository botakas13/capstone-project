package com.ii.store.service;


import com.ii.store.dao.OrderDaoImpl;
import com.ii.store.exception.DatabaseException;
import com.ii.store.model.Order;
import com.ii.store.model.OrderItem;
import com.ii.store.model.OrderStatus;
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OrderDaoImpl} Focuses on lifecycle management,
 * transactional data population, rollbacks, and aggregate loaders.
 */
class OrderDaoImplTest {

    private OrderDaoImpl orderDao;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;
    private MockedStatic<ConnectionPool> mockedConnectionPool;
    private ConnectionPool mockPoolInstance;

    /**
     * Sets up the testing environment before each test method execution.
     * Stubs static connection management and registers basic pipeline targets.
     *
     * @throws SQLException if a database architecture setup fails
     */
    @BeforeEach
    void setUp() throws SQLException {
        orderDao = new OrderDaoImpl();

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
     * Terminates the static lifecycle context registration hook safely.
     */
    @AfterEach
    void tearDown() {
        mockedConnectionPool.close();
    }

    /**
     * Verifies that {@link OrderDaoImpl#save(Order)} completes successfully, managing
     * manual transaction boundary commits and batch executions for items.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void save_ShouldReturnTrueAndCommit_WhenDataIsClean() throws SQLException {
        Order order = createSampleOrder();
        ResultSet mockKeys = mock(ResultSet.class);

        when(mockStatement.executeUpdate()).thenReturn(1);
        when(mockStatement.getGeneratedKeys()).thenReturn(mockKeys);
        when(mockKeys.next()).thenReturn(true);
        when(mockKeys.getLong(1)).thenReturn(101L);
        when(mockStatement.executeBatch()).thenReturn(new int[]{1});

        boolean result = orderDao.save(order);

        assertTrue(result);
        assertEquals(101L, order.getId());
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).commit();
        verify(mockConnection).setAutoCommit(true);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#save(Order)} activates a transaction rollback
     * whenever an error is encountered during the batch injection.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void save_ShouldRollbackAndThrowDatabaseException_WhenSQLExceptionOccurs() throws SQLException {
        Order order = createSampleOrder();
        when(mockStatement.executeUpdate()).thenThrow(new SQLException("Deadlock"));

        assertThrows(DatabaseException.class, () -> orderDao.save(order));
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#findByUserId(Long)} retrieves records and safely
     * parses basic structural entity timestamps.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findByUserId_ShouldReturnOrderList_WhenUserHasHistory() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);

        when(mockResultSet.getLong("order_id")).thenReturn(500L);
        when(mockResultSet.getLong("user_id")).thenReturn(1L);
        when(mockResultSet.getString("status")).thenReturn("PAID");
        when(mockResultSet.getDouble("price_order")).thenReturn(250.0);
        when(mockResultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        List<Order> result = orderDao.findByUserId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(500L, result.get(0).getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#findAll()} extracts complex mapping domains, including
     * parsing sub-items queries sequentially.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void findAll_ShouldLoadOrdersWithNestedItems_WhenCalledByAdmin() throws SQLException {
        ResultSet mockItemsResultSet = mock(ResultSet.class);
        PreparedStatement mockItemsStatement = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(contains("FROM orders"))).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(contains("FROM order_items"))).thenReturn(mockItemsStatement);

        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getLong("order_id")).thenReturn(99L);
        when(mockResultSet.getLong("user_id")).thenReturn(2L);
        when(mockResultSet.getString("status")).thenReturn("DELIVERED");
        when(mockResultSet.getDouble("price_order")).thenReturn(80.0);
        when(mockResultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        when(mockItemsStatement.executeQuery()).thenReturn(mockItemsResultSet);
        when(mockItemsResultSet.next()).thenReturn(true, false);
        when(mockItemsResultSet.getLong("id")).thenReturn(1001L);
        when(mockItemsResultSet.getLong("product_id")).thenReturn(44L);
        when(mockItemsResultSet.getDouble("price")).thenReturn(80.0);
        when(mockItemsResultSet.getInt("quantity")).thenReturn(1);

        List<Order> result = orderDao.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
        assertEquals(44L, result.get(0).getItems().get(0).getProduct().getId());
    }

    private Order createSampleOrder() {
        Order order = new Order.Builder()
                .userId(1L)
                .status(OrderStatus.NEW)
                .totalPrice(150.0)
                .build();
        List<OrderItem> items = new ArrayList<>();
        Product product = new Product();
        product.setId(10L);
        items.add(new OrderItem(1L, null, product, 2, 75.0));
        order.setItems(items);
        return order;
    }

    /**
     * Verifies that {@link OrderDaoImpl#updateStatus(Long, String)} returns true when
     * target order state column rows are updated.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void updateStatus_ShouldReturnTrue_WhenRowIsSuccessfullyModified() throws SQLException {
        when(mockStatement.executeUpdate()).thenReturn(1);

        boolean result = orderDao.updateStatus(200L, "CANCELLED");

        assertTrue(result);
        verify(mockStatement).setString(1, "CANCELLED");
        verify(mockStatement).setLong(2, 200L);
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#updateStatus(Long, String)} wraps database errors
     * into the domain exception representation wrapper layer.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void updateStatus_ShouldThrowDatabaseException_WhenQueryFails() throws SQLException {
        when(mockStatement.executeUpdate()).thenThrow(new SQLException("Connection reset"));

        assertThrows(DatabaseException.class, () -> orderDao.updateStatus(200L, "PAID"));
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#fetchCustomerOrderHistory(Long)} properly converts
     * flat dense tabular SQL JOIN datasets into a structured hierarchy of object domains.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void fetchCustomerOrderHistory_ShouldMapJoinedRowsToHierarchicalStructure() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, true, false);

        when(mockResultSet.getLong("order_id")).thenReturn(333L);
        when(mockResultSet.getString("status")).thenReturn("NEW");
        when(mockResultSet.getDouble("price_order")).thenReturn(50.0);
        when(mockResultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        when(mockResultSet.getLong("order_item_id")).thenReturn(1001L, 1002L);
        when(mockResultSet.getLong("product_id")).thenReturn(5L, 6L);
        when(mockResultSet.getDouble("price")).thenReturn(20.0, 30.0);
        when(mockResultSet.getInt("quantity")).thenReturn(1, 1);
        when(mockResultSet.getDouble("price_at_purchase")).thenReturn(20.0, 30.0);

        List<Order> result = orderDao.fetchCustomerOrderHistory(1L);

        assertNotNull(result);
        assertEquals(1, result.size(), "Ряды одного заказа должны сгруппироваться в одну сущность Order");
        Order parsedOrder = result.get(0);
        assertEquals(333L, parsedOrder.getId());
        assertEquals(2, parsedOrder.getItems().size(), "Order должен содержать оба вложенных OrderItem");

        assertEquals(5L, parsedOrder.getItems().get(0).getProduct().getId());
        assertEquals(6L, parsedOrder.getItems().get(1).getProduct().getId());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }

    /**
     * Verifies that {@link OrderDaoImpl#fetchCustomerOrderHistory(Long)} returns an empty
     * result collection safely without throwing failures when no matches exist.
     *
     * @throws SQLException if an intentional pipeline verification trace fails
     */
    @Test
    void fetchCustomerOrderHistory_ShouldReturnEmptyList_WhenNoLogsFound() throws SQLException {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        List<Order> result = orderDao.fetchCustomerOrderHistory(99L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockPoolInstance).releaseConnection(mockConnection);
    }
}

