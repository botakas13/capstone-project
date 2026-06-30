package com.ii.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.ii.store.dao.CartDao;
import com.ii.store.model.Cart;
import com.ii.store.model.CartItem;
import com.ii.store.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests verifying behavioral workflows, structural business boundaries,
 * and price summation rules inside the CartServiceImpl processing layer.
 */
@ExtendWith(MockitoExtension.class)
public class CartServiceImplTest {

    @Mock
    private CartDao cartDao;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart sampleCart;
    private Product sampleProduct;
    private CartItem sampleItem;

    /**
     * Prepares shared test fixtures and stateful domain objects before executing each case.
     */
    @BeforeEach
    public void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(202L);
        sampleProduct.setName("Mechanical Keyboard");
        sampleProduct.setPrice(100.0);

        sampleItem = new CartItem();
        sampleItem.setProduct(sampleProduct);
        sampleItem.setQuantity(3); // 3 * 100.0 = 300.0

        List<CartItem> items = new ArrayList<>();
        items.add(sampleItem);

        sampleCart = new Cart();
        sampleCart.setId(88L);
        sampleCart.setItems(items);
    }

    /**
     * Verifies that the orchestration layer correctly delegates downstream queries
     * to resolve or create valid cart instances matching requested customer IDs.
     */
    @Test
    @DisplayName("getCartByUserId: Should return active cart data block matching profile user ID")
    public void shouldReturnCartByUserIdSuccessfully() {
        when(cartDao.findOrCreateCartByUserId(1L)).thenReturn(sampleCart);

        Cart result = cartService.getCartByUserId(1L);

        assertNotNull(result, "Resolved model wrapper profile cannot be null.");
        assertEquals(88L, result.getId());
        verify(cartDao, times(1)).findOrCreateCartByUserId(1L);
    }

    /**
     * Verifies that adding items passes validation controls successfully
     * and maps processing requests directly to underlying data adaptors.
     */
    @Test
    @DisplayName("addProductToCart: Should invoke DAO attachment logic when quantity parameters are positive")
    public void shouldAddProductToCartSuccessfully() {
        when(cartDao.addItemToCart(88L, 202L, 5)).thenReturn(true);

        boolean result = cartService.addProductToCart(88L, 202L, 5);

        assertTrue(result, "Operational routing path must confirm success state true.");
        verify(cartDao, times(1)).addItemToCart(88L, 202L, 5);
    }

    /**
     * Verifies defensive boundary protection intercepts zero parameters immediately,
     * aborting execution loops and preventing illegal database insertions.
     */
    @Test
    @DisplayName("addProductToCart: Should reject addition immediately and return false when quantity is zero")
    public void shouldRejectAdditionWhenQuantityIsZero() {
        boolean result = cartService.addProductToCart(88L, 202L, 0);

        assertFalse(result, "Should stop sequence when processing unauthorized item bounds.");
        verifyNoInteractions(cartDao);
    }

    /**
     * Verifies database rows deletion mapping logic functions seamlessly
     * when processing targeted product item keys.
     */
    @Test
    @DisplayName("removeProductFromCart: Should route record destruction downward by unique item primary key")
    public void shouldRemoveProductFromCartSuccessfully() {
        when(cartDao.removeItemFromCart(555L)).thenReturn(true);

        boolean result = cartService.removeProductFromCart(555L);

        assertTrue(result);
        verify(cartDao, times(1)).removeItemFromCart(555L);
    }

    /**
     * Verifies that full basket purges trigger transactional flushing mechanisms
     * matching global relational data schemas.
     */
    @Test
    @DisplayName("clearAllCartContent: Should trigger complete schema record flushes inside targeted tables")
    public void shouldClearAllCartContentSuccessfully() {
        when(cartDao.clearCart(88L)).thenReturn(true);

        boolean result = cartService.clearAllCartContent(88L);

        assertTrue(result);
        verify(cartDao, times(1)).clearCart(88L);
    }

    /**
     * Verifies mathematical calculation engines correctly sum active inventory lines
     * by mapping product unit values across selected checkout quantities.
     */
    @Test
    @DisplayName("calculateCartTotal: Should aggregate correct mathematical price total from active lines")
    public void shouldCalculateCartTotalAccurately() {
        double result = cartService.calculateCartTotal(sampleCart);

        assertEquals(300.0, result, "Financial summation engine computations must stay accurate.");
    }

    /**
     * Verifies that math operations return fallback zero limits immediately
     * if target calculation entries process null or completely empty entities.
     */
    @Test
    @DisplayName("calculateCartTotal: Should return zero balance boundaries when target metadata is empty or null")
    public void shouldReturnZeroTotalWhenCartIsEmptyOrNull() {
        double resultNull = cartService.calculateCartTotal(null);
        assertEquals(0.0, resultNull, "Null inputs must map straight to zero balances.");

        Cart emptyCart = new Cart();
        emptyCart.setItems(Collections.emptyList());
        double resultEmpty = cartService.calculateCartTotal(emptyCart);
        assertEquals(0.0, resultEmpty, "Empty data frameworks must drop total balances down to zero.");
    }
}
