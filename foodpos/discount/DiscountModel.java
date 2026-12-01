package com.foodpos.discount;

import com.foodpos.util.Money;

import java.io.Serializable;
import java.time.LocalDate;

/** A percentage discount code with a minimum order value and an expiry date. */
public class DiscountModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private int discountId;
    private String code;
    private String description;
    private double percentage;
    private double minOrderAmount;
    private LocalDate validUntil;
    private boolean active;

    public DiscountModel(int discountId, String code, String description, double percentage,
                         double minOrderAmount, LocalDate validUntil) {
        this.discountId = discountId;
        this.code = code.toUpperCase();
        this.description = description;
        this.percentage = percentage;
        this.minOrderAmount = minOrderAmount;
        this.validUntil = validUntil;
        this.active = true;
    }

    public int getDiscountId() {
        return discountId;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public double getPercentage() {
        return percentage;
    }

    public double getMinOrderAmount() {
        return minOrderAmount;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isExpired(LocalDate today) {
        return today.isAfter(validUntil);
    }

    /** Returns null if the code can be used, otherwise the reason it cannot. */
    public String getInapplicableReason(double orderSubtotal, LocalDate today) {
        if (!active) {
            return "This discount is not active.";
        }
        if (isExpired(today)) {
            return "This discount expired on " + validUntil + ".";
        }
        if (orderSubtotal < minOrderAmount) {
            return "Minimum order of " + Money.format(minOrderAmount) + " required.";
        }
        return null;
    }

    public double calculateDiscount(double amount) {
        return Money.round(amount * percentage / 100.0);
    }
}
