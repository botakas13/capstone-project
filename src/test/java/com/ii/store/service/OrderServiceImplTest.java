package com.ii.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.ii.store.dao.CartDao;
import com.ii.store.dao.OrderDao;
import com.ii.store.model.Cart;
import com.ii.store.model.CartItem;
import com.ii.store.model.Order;
import com.ii.store.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests verifying business logic flows, transactional checkpoints,
 * and payment validation constraints inside OrderServiceImpl layer.
 */
@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private CartDao cartDao;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Cart sampleCart;
    private Product sampleProduct;

    /**
     * Prepares standard test fixture configurations and domain objects before executing each case.
     */
    @BeforeEach
    public void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(101L);
        sampleProduct.setName("Java Book");
        sampleProduct.setPrice(50.0);

        CartItem cartItem = new CartItem();
        cartItem.setProduct(sampleProduct);
        cartItem.setQuantity(2);

        List<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        sampleCart = new Cart();
        sampleCart.setId(55L);
        sampleCart.setItems(items);
    }

    /**
     * Verifies that a valid shopping cart and 16-digit payment card successfully persist
     * a new paid order and purge the active database cart tables.
     */
    @Test
    @DisplayName("createFinalOrder: Should create order and clear cart when details are valid")
    public void shouldCreateFinalOrderSuccessfully() {
        String validCard = "1234567812345678";
        when(orderDao.save(any(Order.class))).thenReturn(true);

        boolean result = orderService.createFinalOrder(1L, sampleCart, 10L, validCard);

        assertTrue(result, "Order processing must return true upon successful database persistence.");
        verify(orderDao, times(1)).save(any(Order.class));
        verify(cartDao, times(1)).clearCart(55L);
    }

    /**
     * Verifies that the service rejects checkout requests by returning false
     * if the incoming cart reference is null or contains empty items.
     */
    @Test
    @DisplayName("createFinalOrder: Should return false when cart structure is null or empty")
    public void shouldReturnFalseWhenCartIsEmpty() {
        boolean resultNullCart = orderService.createFinalOrder(1L, null, 10L, "1234567812345678");
        assertFalse(resultNullCart, "Should reject placement when cart structure is completely null.");

        Cart emptyCart = new Cart();
        emptyCart.setItems(Collections.emptyList());
        boolean resultEmptyCart = orderService.createFinalOrder(1L, emptyCart, 10L, "1234567812345678");
        assertFalse(resultEmptyCart, "Should reject placement when cart item tracking list is empty.");

        verifyNoInteractions(orderDao);
    }

    /**
     * Verifies that payment formatting anomalies outside the 16-digit card standard
     * abort processing and throw IllegalArgumentException.
     */
    @Test
    @DisplayName("createFinalOrder: Should throw IllegalArgumentException when card format fails constraints")
    public void shouldThrowExceptionWhenCardIsInvalid() {
        String shortCard = "12345";

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createFinalOrder(1L, sampleCart, 10L, shortCard);
        }, "Should throw an exception if the card does not match the 16-digit validation requirement.");

        verifyNoInteractions(orderDao);
        verifyNoInteractions(cartDao);
    }


    /**
     * Verifies routing paths accurately fetch customer transaction rows
     * matching the requested account identifiers.
     */
    @Test
    @DisplayName("getOrderHistoryByuserId: Should extract historical purchase streams from DAO")
    public void shouldReturnOrderHistorySuccessfully() {
        List<Order> expectedHistory = Arrays.asList(new Order(), new Order());
        when(orderDao.fetchCustomerOrderHistory(1L)).thenReturn(expectedHistory);

        List<Order> actualHistory = orderService.getOrderHistoryByuserId(1L);

        assertEquals(2, actualHistory.size(), "Should return matching historical streams.");
        verify(orderDao, times(1)).fetchCustomerOrderHistory(1L);
    }

    /**
     * Verifies that the refund policy workflow successfully triggers a data update
     * setting the target tracking state to RETURNED.
     */
    @Test
    @DisplayName("requestProductReturn: Should update system status state to RETURNED")
    public void shouldProcessProductReturnRequest() {
        when(orderDao.updateStatus(99L, "RETURNED")).thenReturn(true);

        boolean result = orderService.requestProductReturn(99L);

        assertTrue(result, "Should confirm update execution status successfully.");
        verify(orderDao, times(1)).updateStatus(99L, "RETURNED");
    }

    /**
     * Verifies that administration workflows successfully extract
     * total platform-wide order logging histories.
     */
    @Test
    @DisplayName("getAllGlobalOrders: Should return all system transaction logs")
    public void shouldFetchAllGlobalOrders() {
        List<Order> globalOrders = Arrays.asList(new Order());
        when(orderDao.findAll()).thenReturn(globalOrders);

        List<Order> result = orderService.getAllGlobalOrders();

        assertEquals(1, result.size());
        verify(orderDao, times(1)).findAll();
    }
}
