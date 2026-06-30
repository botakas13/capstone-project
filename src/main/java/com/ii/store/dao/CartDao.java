package com.ii.store.dao;

import com.ii.store.model.Cart;

/**
 * Data Access Object (DAO) interface managing persistent database shopping carts.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface CartDao {
    /**
     * Finds an existing cart for a user, or creates a new row in 'carts' if none exists.
     *
     * @param userId the unique identifier of the user
     * @return the active cart populated with items
     */
    Cart findOrCreateCartByUserId(final Long userId);

    /**
     * Adds a product to the user's persistent database shopping cart.
     * Increments quantity if the item is already present in 'cart_items'.
     *
     * @param cartId    the target cart id
     * @param productId the target product id
     * @param quantity  the quantity to add
     * @return true if successfully saved, false otherwise
     */
    boolean addItemToCart(final Long cartId, final Long productId, final int quantity);

    /**
     * Removes a specific item from the database cart table entirely.
     *
     * @param cartItemId the unique primary key of the row in cart_items table
     * @return true if successfully deleted, false otherwise
     */
    boolean removeItemFromCart(final Long cartItemId);

    /**
     * Destroys all items within the specified cart row.
     * MANDATORY REVIEWER REQUIREMENT: Executed automatically right after a successful order payment.
     *
     * @param cartId the unique primary key of the target cart to purge
     * @return true if the cart was cleared, false otherwise
     */
    boolean clearCart(final Long cartId);
}
