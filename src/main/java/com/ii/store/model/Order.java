package com.ii.store.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a customer order within the "ii" store.
 * Fully synchronized with the 9-table 3NF database schema and supports the Builder pattern.
 *
 * @author ii_store_developer
 * @since 2026
 */
public class Order {
    private Long id;
    private Long userId;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private Long deliveryAddressId;
    private double totalPrice;
    private Long paymentId;
    private List<OrderItem> items = new ArrayList<>();
    ;

    public Order() {
    }

    private Order(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.createdAt = builder.createdAt;
        this.status = builder.status;
        this.deliveryAddressId = builder.deliveryAddressId;
        this.totalPrice = builder.totalPrice;
        this.paymentId = builder.paymentId;
        this.items = builder.items;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(final OrderStatus status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(final Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getDeliveryAddressId() {
        return deliveryAddressId;
    }

    public static class Builder {
        private Long id;
        private Long userId;
        private LocalDateTime createdAt = LocalDateTime.now();
        private OrderStatus status = OrderStatus.PENDING;
        private Long deliveryAddressId;
        private double totalPrice;
        private Long paymentId;
        private List<OrderItem> items = new ArrayList<>();

        public Builder id(final Long id) {
            this.id = id;
            return this;
        }

        public Builder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder status(final OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder deliveryAddressId(Long deliveryAddressId) {
            this.deliveryAddressId = deliveryAddressId;
            return this;
        }

        public Builder totalPrice(final double totalPrice) {
            this.totalPrice = totalPrice;
            return this;
        }

        public Builder paymentId(final Long paymentId) {
            this.paymentId = paymentId;
            return this;
        }

        public Builder items(final List<OrderItem> items) {
            this.items = items;
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }
}
