package com.ii.store.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a shopping cart instance connected to a specific user.
 */
public class Cart {
    private Long id;
    private Long userId;
    private List<CartItem> items = new ArrayList<>();

    public Cart() {
    }

    public Cart(final Long id, final Long userId, final List<CartItem> items) {
        this.id = id;
        this.userId = userId;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(final List<CartItem> items) {
        this.items = items;
    }
}
