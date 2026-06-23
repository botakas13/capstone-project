package com.ii.store.model;

import java.lang.module.ModuleDescriptor;

/**
 * Domain entity representing a retail product within the "ii" clothing store.
 * Fully synchronized with the 9-table relational database design.
 *
 * @author ii_store_developer
 * @since 2026
 */
public class Product {
    private Long id;                  // Соответствует product_id в БД
    private Category category;        // Объект категории вместо старых строк categoryEn/categoryRu
    private String name;              // Соответствует name в БД
    private String description;       // Соответствует description в БД
    private double price;             // Цена товара
    private int stockQuantity;


    public Product() {
    }

    private Product(final Builder builder) {
        this.id = builder.id;
        this.category = builder.category;
        this.name = builder.name;
        this.description = builder.description;
        this.price = builder.price;
        this.stockQuantity = builder.stockQuantity;
    }

    /**
     * Static Builder class for fluent Product entity initialization.
     */
    public static class Builder {
        private Long id;
        private Category category;
        private String name;
        private String description;
        private double price;
        private int stockQuantity;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder category(Category category) {
            this.category = category;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder price(double price) {
            this.price = price;
            return this;
        }

        public Builder stockQuantity(int stockQuantity) {
            this.stockQuantity = stockQuantity;
            return this;
        }

        public Product build() {
            return new Product(this);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(final Category category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(final double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(final int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}