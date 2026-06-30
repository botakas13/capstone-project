package com.ii.store.service;

import com.ii.store.dao.CartDao;
import com.ii.store.model.Cart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service implementation layer managing shopping cart domain mechanics.
 * Acts as the intermediate layer between controllers and transactional data mapping.
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartDao cartDao;

    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);

    /**
     * {@inheritDoc}
     */
    @Override
    public Cart getCartByUserId(Long userId) {
        logger.info("Business request: loading core cart profile for user ID: {}", userId);
        return cartDao.findOrCreateCartByUserId(userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addProductToCart(Long cartId, Long productId, int quantity) {
        if (quantity == 0) {
            logger.warn("Rejected addProductToCart: Quantity must be greater than zero. Received: {}", quantity);
            return false;
        }
        logger.info("Business request: adding product ID {} x{} units to cart ID {}", productId, quantity, cartId);
        return cartDao.addItemToCart(cartId, productId, quantity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeProductFromCart(Long cartItemId) {
        logger.info("Business request: destroying cart item row from cart_items table with primary key ID: {}", cartItemId);
        return cartDao.removeItemFromCart(cartItemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean clearAllCartContent(Long cartId) {
        logger.info("Business request: executing full database purge on items inside cart row: {}", cartId);
        return cartDao.clearCart(cartId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateCartTotal(Cart cart) {
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return 0.0;
        }

        double finalTotal = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        logger.debug("Cart calculations completed. Current balance for cart ID {} is: ${}", cart.getId(), finalTotal);
        return finalTotal;
    }
}
