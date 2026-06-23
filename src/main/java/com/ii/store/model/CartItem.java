package com.ii.store.model;

/**
 * Domain entity for a product line inside a user's database shopping cart.
 */
public class CartItem {
    private Long id;
    private Long cartId;
    private Product product;
    private int quantity;

    public CartItem() {
    }

    public CartItem(final Long id, final Long cartId, final Product product, final int quantity) {
        this.id = id;
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(final Long cartId) {
        this.cartId = cartId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(final Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(final int quantity) {
        this.quantity = quantity;
    }
}
