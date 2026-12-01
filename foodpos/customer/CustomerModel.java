package com.foodpos.customer;

import java.io.Serializable;

public class CustomerModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private int customerId;
    private String name;
    private String phone;
    private String email;
    private int loyaltyPoints;

    public CustomerModel(int customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.loyaltyPoints = 0;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            loyaltyPoints += points;
        }
    }

    /** Spends points. Returns false if the customer does not have enough. */
    public boolean redeemLoyaltyPoints(int points) {
        if (points <= 0 || points > loyaltyPoints) {
            return false;
        }
        loyaltyPoints -= points;
        return true;
    }

    /** Takes points back (for example when an order is refunded); never goes below zero. */
    public void removeLoyaltyPoints(int points) {
        if (points > 0) {
            loyaltyPoints = Math.max(0, loyaltyPoints - points);
        }
    }
}
