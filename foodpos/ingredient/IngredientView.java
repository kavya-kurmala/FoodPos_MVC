package com.foodpos.ingredient;

import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;

import java.util.List;

public class IngredientView extends BaseView {

    public IngredientView(ConsoleInput input) {
        super(input);
    }

    public int readMenuChoice() {
        return readMenuChoice("INVENTORY", "Back",
                "View all ingredients", "Add ingredient", "Restock ingredient",
                "Update ingredient", "Delete ingredient", "Low-stock report");
    }

    public void displayIngredients(List<IngredientModel> list) {
        title("Ingredients");
        if (list.isEmpty()) {
            showMessage("  (no ingredients yet)");
            return;
        }
        System.out.println(String.format("%-4s %-20s %10s %-6s %10s  %s", "ID", "Name", "In stock", "Unit", "Reorder at", ""));
        System.out.println(line(64));
        for (IngredientModel i : list) {
            System.out.println(String.format("%-4d %-20s %10.2f %-6s %10.2f  %s",
                    i.getIngredientId(), truncate(i.getName(), 20), i.getQuantityInStock(),
                    i.getUnit(), i.getReorderLevel(), i.isLowStock() ? "<< LOW" : ""));
        }
    }

    public void displayLowStock(List<IngredientModel> list) {
        title("Low-stock report");
        if (list.isEmpty()) {
            showMessage("  All ingredients are above their reorder level.");
            return;
        }
        for (IngredientModel i : list) {
            System.out.println(String.format("  %-20s %8.2f %s left (reorder at %.2f)",
                    i.getName(), i.getQuantityInStock(), i.getUnit(), i.getReorderLevel()));
        }
    }

    /** Shown right after an order consumes stock. */
    public void showLowStockAlert(List<IngredientModel> list) {
        System.out.println();
        System.out.println("  *** LOW STOCK ALERT ***");
        for (IngredientModel i : list) {
            System.out.println(String.format("  - %s: %.2f %s left (reorder at %.2f)",
                    i.getName(), i.getQuantityInStock(), i.getUnit(), i.getReorderLevel()));
        }
    }

    public int readIngredientId() {
        return input.readInt("Ingredient ID: ");
    }

    public String readName() {
        return input.readRequired("Ingredient name: ");
    }

    public String readUnit() {
        return input.readRequired("Unit (kg, l, pcs ...): ");
    }

    public double readQuantity(String label) {
        return input.readDouble(label + ": ", 0.0);
    }

    public double readReorderLevel() {
        return input.readDouble("Reorder level (alert when stock <= this): ", 0.0);
    }

    /** Blank input keeps the current value. */
    public String readOptionalName(String current) {
        return input.readLine("New name [" + current + "]: ");
    }

    public String readOptionalUnit(String current) {
        return input.readLine("New unit [" + current + "]: ");
    }

    /** Returns null to keep the current value. */
    public Double readOptionalReorderLevel(double current) {
        return input.readOptionalDouble("New reorder level [" + current + "]: ", 0.0);
    }

    public boolean confirmDelete(String name) {
        return input.readYesNo("Delete ingredient '" + name + "'?");
    }
}
