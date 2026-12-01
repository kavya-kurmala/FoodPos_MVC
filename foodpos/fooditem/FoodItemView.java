package com.foodpos.fooditem;

import com.foodpos.ingredient.IngredientModel;
import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;
import com.foodpos.util.Money;

import java.util.List;
import java.util.Map;

public class FoodItemView extends BaseView {

    public FoodItemView(ConsoleInput input) {
        super(input);
    }

    public int readMenuChoice() {
        return readMenuChoice("FOOD MENU MANAGEMENT", "Back",
                "View all items", "View available items", "Search items", "Add item",
                "Update item", "Toggle availability", "Manage recipe (ingredients)", "Delete item");
    }

    public void displayItems(String heading, List<FoodItemModel> items) {
        title(heading);
        if (items.isEmpty()) {
            showMessage("  (nothing to show)");
            return;
        }
        System.out.println(String.format("%-4s %-24s %-14s %10s  %s", "ID", "Name", "Category", "Price", "Status"));
        System.out.println(line(66));
        for (FoodItemModel f : items) {
            System.out.println(String.format("%-4d %-24s %-14s %10.2f  %s",
                    f.getItemId(), truncate(f.getName(), 24), truncate(f.getCategory(), 14),
                    f.getPrice(), f.isAvailable() ? "Available" : "Unavailable"));
        }
    }

    public void displayRecipe(FoodItemModel item, List<IngredientModel> ingredients) {
        title("Recipe: " + item.getName() + " (per portion)");
        if (item.getRecipe().isEmpty()) {
            showMessage("  (no ingredients linked - stock will not be tracked for this item)");
            return;
        }
        for (Map.Entry<Integer, Double> e : item.getRecipe().entrySet()) {
            String name = "Ingredient #" + e.getKey() + " (deleted)";
            String unit = "";
            for (IngredientModel i : ingredients) {
                if (i.getIngredientId() == e.getKey()) {
                    name = i.getName();
                    unit = i.getUnit();
                }
            }
            System.out.println(String.format("  #%-3d %-20s %8.3f %s", e.getKey(), name, e.getValue(), unit));
        }
    }

    public void displayIngredientChoices(List<IngredientModel> ingredients) {
        System.out.println("  Available ingredients:");
        for (IngredientModel i : ingredients) {
            System.out.println(String.format("    #%-3d %s (%s)", i.getIngredientId(), i.getName(), i.getUnit()));
        }
    }

    public int readRecipeChoice() {
        return readMenuChoice("RECIPE", "Back", "Add / change an ingredient", "Remove an ingredient");
    }

    public int readItemId() {
        return input.readInt("Item ID: ");
    }

    public int readIngredientId() {
        return input.readInt("Ingredient ID: ");
    }

    public double readQuantityPerPortion(String unit) {
        return input.readDouble("Quantity per portion (" + unit + "): ", 0.001);
    }

    public String readName() {
        return input.readRequired("Item name: ");
    }

    public String readCategory() {
        return input.readRequired("Category: ");
    }

    public double readPrice() {
        return input.readDouble("Price: ", 0.01);
    }

    public String readOptionalName(String current) {
        return input.readLine("New name [" + current + "]: ");
    }

    public String readOptionalCategory(String current) {
        return input.readLine("New category [" + current + "]: ");
    }

    public Double readOptionalPrice(double current) {
        return input.readOptionalDouble("New price [" + current + "]: ", 0.01);
    }

    public String readSearchText() {
        return input.readRequired("Search (name or category): ");
    }

    public boolean confirmDelete(String name) {
        return input.readYesNo("Delete '" + name + "'?");
    }

    public void displayPrice(FoodItemModel item) {
        showMessage("  " + item.getName() + " - " + Money.format(item.getPrice()));
    }
}
