package com.ii.store.model;

import java.time.LocalDateTime;

/**
 * Domain entity managing payment details and transaction history.
 */
public class Payment {
    private Long id;
    private Long orderId;
    private String cardNumber;
    private double amount;
    private LocalDateTime paymentDate;

    public Payment() {
    }

    public Payment(final Long id, final Long orderId, final String cardNumber, final double amount, final LocalDateTime paymentDate) {
        this.id = id;
        this.orderId = orderId;
        this.cardNumber = cardNumber;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(final Long orderId) {
        this.orderId = orderId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(final String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(final double amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(final LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
}
