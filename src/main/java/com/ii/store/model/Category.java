package com.ii.store.model;

/**
 * Domain entity representing product categories with bilingual support.
 */
public class Category {
    private Long id;
    private String nameEn;
    private String nameRu;

    public Category() {
    }

    public Category(final Long id, final String nameEn, final String nameRu) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameRu = nameRu;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(final String nameEn) {
        this.nameEn = nameEn;
    }

    public String getNameRu() {
        return nameRu;
    }

    public void setNameRu(final String nameRu) {
        this.nameRu = nameRu;
    }
}

