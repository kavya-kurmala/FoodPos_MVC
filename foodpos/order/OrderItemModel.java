package com.foodpos.order;

import com.foodpos.util.Money;

import java.io.Serializable;

/** One line of an order. Name and price are copied at order time so later menu edits don't change old bills. */
public class OrderItemModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int foodItemId;
    private final String name;
    private final double unitPrice;
    private int quantity;

    public OrderItemModel(int foodItemId, String name, double unitPrice, int quantity) {
        this.foodItemId = foodItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getFoodItemId() {
        return foodItemId;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity(int amount) {
        quantity += amount;
    }

    public double getLineTotal() {
        return Money.round(unitPrice * quantity);
    }
}
