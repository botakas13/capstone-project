package com.ii.store.model;

/**
 * Domain entity representing a customer's shipping address.
 */
public class Address {
    private Long id;
    private Long userId;
    private String phone;
    private String city;
    private String street;
    private String building;
    private String apartment;


    public Address() {
    }

    public Address(final Long id, final Long userId, final String phone, final String city, final String street, final String apartment, final String building) {
        this.id = id;
        this.userId = userId;
        this.phone = phone;
        this.city = city;
        this.street = street;
        this.apartment = apartment;
        this.building = building;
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

    public String getCity() {
        return city;
    }

    public void setCity(final String city) {
        this.city = city;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(final String street) {
        this.street = street;
    }

    public String getApartment() {
        return apartment;
    }

    public void setApartment(final String apartment) {
        this.apartment = apartment;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(final String building) {
        this.building = building;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
