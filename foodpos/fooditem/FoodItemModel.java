package com.foodpos.fooditem;

import com.foodpos.util.Money;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A menu item. The recipe maps ingredientId -> quantity needed for ONE portion. */
public class FoodItemModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private int itemId;
    private String name;
    private String category;
    private double price;
    private boolean available;
    private final Map<Integer, Double> recipe = new LinkedHashMap<Integer, Double>();

    public FoodItemModel(int itemId, String name, String category, double price) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    public int getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double calculatePrice(int quantity) {
        return Money.round(price * quantity);
    }

    public Map<Integer, Double> getRecipe() {
        return Collections.unmodifiableMap(recipe);
    }

    public void setRecipeQuantity(int ingredientId, double quantityPerPortion) {
        recipe.put(ingredientId, quantityPerPortion);
    }

    public boolean removeRecipeIngredient(int ingredientId) {
        return recipe.remove(ingredientId) != null;
    }

    public boolean usesIngredient(int ingredientId) {
        return recipe.containsKey(ingredientId);
    }

    /** Ingredients needed to make the given number of portions. */
    public Map<Integer, Double> getRequiredIngredients(int portions) {
        Map<Integer, Double> required = new LinkedHashMap<Integer, Double>();
        for (Map.Entry<Integer, Double> e : recipe.entrySet()) {
            required.put(e.getKey(), e.getValue() * portions);
        }
        return required;
    }
}
