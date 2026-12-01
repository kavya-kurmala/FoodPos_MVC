package com.foodpos.ingredient;

import java.io.Serializable;

public class IngredientModel implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final double EPSILON = 1e-9;

    private int ingredientId;
    private String name;
    private double quantityInStock;
    private String unit;
    private double reorderLevel;

    public IngredientModel(int ingredientId, String name, double quantityInStock, String unit, double reorderLevel) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.quantityInStock = quantityInStock;
        this.unit = unit;
        this.reorderLevel = reorderLevel;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantityInStock() {
        return quantityInStock;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(double reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean hasStock(double quantity) {
        return quantityInStock + EPSILON >= quantity;
    }

    /** Removes stock. Returns false (and changes nothing) if there is not enough. */
    public boolean consume(double quantity) {
        if (quantity < 0 || !hasStock(quantity)) {
            return false;
        }
        quantityInStock = Math.max(0, quantityInStock - quantity);
        return true;
    }

    public void restock(double quantity) {
        if (quantity > 0) {
            quantityInStock += quantity;
        }
    }

    public boolean isLowStock() {
        return quantityInStock <= reorderLevel + EPSILON;
    }
}
