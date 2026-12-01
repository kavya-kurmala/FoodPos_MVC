package com.foodpos.order;

import com.foodpos.fooditem.FoodItemModel;
import com.foodpos.util.Money;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** An order with its pricing rules: subtotal, discount, loyalty redemption, 5% tax and total. */
public class OrderModel implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status { OPEN, PAID, CANCELLED }

    public static final double TAX_RATE = 0.05;

    private final int orderId;
    private final int customerId;          // 0 = walk-in customer
    private final String customerName;
    private final List<OrderItemModel> items = new ArrayList<OrderItemModel>();
    private Status status;
    private String discountCode;
    private double discountAmount;
    private int loyaltyPointsRedeemed;
    private int loyaltyPointsEarned;
    private final LocalDateTime orderDate;

    public OrderModel(int orderId, int customerId, String customerName) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.status = Status.OPEN;
        this.orderDate = LocalDateTime.now();
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItemModel> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Status getStatus() {
        return status;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public int getLoyaltyPointsRedeemed() {
        return loyaltyPointsRedeemed;
    }

    public int getLoyaltyPointsEarned() {
        return loyaltyPointsEarned;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // ---- cart operations ----

    public void addItem(FoodItemModel food, int quantity) {
        for (OrderItemModel line : items) {
            if (line.getFoodItemId() == food.getItemId()) {
                line.increaseQuantity(quantity);
                return;
            }
        }
        items.add(new OrderItemModel(food.getItemId(), food.getName(), food.getPrice(), quantity));
    }

    public boolean removeItem(int foodItemId) {
        Iterator<OrderItemModel> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getFoodItemId() == foodItemId) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // ---- pricing ----

    public double calculateSubtotal() {
        double sum = 0;
        for (OrderItemModel line : items) {
            sum += line.getLineTotal();
        }
        return Money.round(sum);
    }

    public void applyDiscount(String code, double amount) {
        this.discountCode = code;
        this.discountAmount = Math.min(amount, calculateSubtotal());
    }

    public void setLoyaltyPointsRedeemed(int points) {
        this.loyaltyPointsRedeemed = points;
    }

    public double calculateTaxableAmount() {
        return Money.round(Math.max(0, calculateSubtotal() - discountAmount - loyaltyPointsRedeemed));
    }

    public double calculateTax() {
        return Money.round(calculateTaxableAmount() * TAX_RATE);
    }

    public double calculateTotal() {
        return Money.round(calculateTaxableAmount() + calculateTax());
    }

    // ---- status ----

    public void markPaid(int pointsEarned) {
        this.status = Status.PAID;
        this.loyaltyPointsEarned = pointsEarned;
    }

    public void cancel() {
        this.status = Status.CANCELLED;
    }
}
