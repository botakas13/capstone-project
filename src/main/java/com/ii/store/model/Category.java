package com.ii.store.model;

/**
 * Domain entity representing product categories with bilingual support.
 */
public class Category {
    private Long id;
    private String name;

    public Category() {
    }

    public Category(final Long id, final String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

}

