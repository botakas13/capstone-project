package com.ii.store.service;

import com.ii.store.model.Cart;

/**
 * Service interface managing business logic operations for the persistent shopping cart.
 * Handles item additions, modifications, and total cost calculations.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface CartService {
    /**
     * Retrieves the persistent cart for a specific user.
     * Automatically seeds a empty cart row if the user does not have one yet.
     *
     * @param userId the unique identifier of the logged-in customer
     * @return the populated Cart entity containing item lines
     */
    Cart getCartByUserId(Long userId);

    /**
     * Appends a specified quantity of a product to the customer's shopping cart.
     *
     * @param cartId    the unique identifier of the target cart record
     * @param productId the unique identifier of the target item to buy
     * @param quantity  the amount of units to add
     * @return true if the database row was updated, false otherwise
     */
    boolean addProductToCart(Long cartId, Long productId, int quantity);

    /**
     * Completely deletes a item line from the active shopping cart layout.
     *
     * @param cartItemId the unique identifier of the row inside cart_items table
     * @return true if the item was successfully deleted, false otherwise
     */
    boolean removeProductFromCart(Long cartItemId);

    /**
     * Clears the entire database cart structure.
     *
     * @param cartId the unique identifier of the target cart to purge
     * @return true if the operation succeeded, false otherwise
     */
    boolean clearAllCartContent(Long cartId);

    /**
     * Dynamically calculates the absolute total monetary price of all items combined.
     * Crucial helper for updating the checkout view total.
     *
     * @param cart the target populated cart object
     * @return the double precision representation of the total order sum
     */
    double calculateCartTotal(Cart cart);
}
