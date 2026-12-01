package com.foodpos.ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Inventory: ingredient CRUD, restocking, and stock checks/consumption used by orders. */
public class IngredientController {

    private final List<IngredientModel> ingredients = new ArrayList<IngredientModel>();
    private final IngredientView view;
    private Predicate<Integer> usageChecker = new Predicate<Integer>() {
        @Override
        public boolean test(Integer id) {
            return false;
        }
    };
    private int nextId = 1;

    public IngredientController(IngredientView view) {
        this.view = view;
    }

    /** Lets this controller ask "is ingredient X used in any recipe?" without depending on FoodItemController. */
    public void setUsageChecker(Predicate<Integer> usageChecker) {
        this.usageChecker = usageChecker;
    }

    // ---- data access ----

    public List<IngredientModel> getAll() {
        return Collections.unmodifiableList(ingredients);
    }

    public void setAll(List<IngredientModel> list) {
        ingredients.clear();
        ingredients.addAll(list);
        nextId = 1;
        for (IngredientModel i : ingredients) {
            nextId = Math.max(nextId, i.getIngredientId() + 1);
        }
    }

    public IngredientModel add(String name, double quantity, String unit, double reorderLevel) {
        IngredientModel ing = new IngredientModel(nextId++, name, quantity, unit, reorderLevel);
        ingredients.add(ing);
        return ing;
    }

    public IngredientModel findById(int id) {
        for (IngredientModel i : ingredients) {
            if (i.getIngredientId() == id) {
                return i;
            }
        }
        return null;
    }

    private IngredientModel findByName(String name) {
        for (IngredientModel i : ingredients) {
            if (i.getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return null;
    }

    public List<IngredientModel> getLowStock() {
        List<IngredientModel> low = new ArrayList<IngredientModel>();
        for (IngredientModel i : ingredients) {
            if (i.isLowStock()) {
                low.add(i);
            }
        }
        return low;
    }

    // ---- stock operations used by the order flow ----

    public boolean hasStockFor(Map<Integer, Double> required) {
        for (Map.Entry<Integer, Double> e : required.entrySet()) {
            IngredientModel ing = findById(e.getKey());
            if (ing == null || !ing.hasStock(e.getValue())) {
                return false;
            }
        }
        return true;
    }

    /** Deducts stock and shows a low-stock alert for anything that dropped to its reorder level. */
    public void consume(Map<Integer, Double> required) {
        List<IngredientModel> touched = new ArrayList<IngredientModel>();
        for (Map.Entry<Integer, Double> e : required.entrySet()) {
            IngredientModel ing = findById(e.getKey());
            if (ing != null) {
                ing.consume(e.getValue());
                if (ing.isLowStock()) {
                    touched.add(ing);
                }
            }
        }
        if (!touched.isEmpty()) {
            view.showLowStockAlert(touched);
        }
    }

    public void restore(Map<Integer, Double> required) {
        for (Map.Entry<Integer, Double> e : required.entrySet()) {
            IngredientModel ing = findById(e.getKey());
            if (ing != null) {
                ing.restock(e.getValue());
            }
        }
    }

    // ---- menu ----

    public void run() {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice()) {
                case 1:
                    view.displayIngredients(ingredients);
                    break;
                case 2:
                    addIngredient();
                    break;
                case 3:
                    restockIngredient();
                    break;
                case 4:
                    updateIngredient();
                    break;
                case 5:
                    deleteIngredient();
                    break;
                case 6:
                    view.displayLowStock(getLowStock());
                    break;
                default:
                    running = false;
            }
        }
    }

    private void addIngredient() {
        String name = view.readName();
        if (findByName(name) != null) {
            view.showError("An ingredient with that name already exists.");
            return;
        }
        String unit = view.readUnit();
        double qty = view.readQuantity("Opening stock");
        double reorder = view.readReorderLevel();
        IngredientModel ing = add(name, qty, unit, reorder);
        view.showSuccess("Added ingredient #" + ing.getIngredientId() + " (" + ing.getName() + ").");
    }

    private void restockIngredient() {
        view.displayIngredients(ingredients);
        IngredientModel ing = findById(view.readIngredientId());
        if (ing == null) {
            view.showError("No such ingredient.");
            return;
        }
        double qty = view.readQuantity("Quantity to add (" + ing.getUnit() + ")");
        ing.restock(qty);
        view.showSuccess(ing.getName() + " now has " + String.format("%.2f", ing.getQuantityInStock())
                + " " + ing.getUnit() + ".");
    }

    private void updateIngredient() {
        view.displayIngredients(ingredients);
        IngredientModel ing = findById(view.readIngredientId());
        if (ing == null) {
            view.showError("No such ingredient.");
            return;
        }
        String name = view.readOptionalName(ing.getName());
        if (!name.isEmpty()) {
            IngredientModel clash = findByName(name);
            if (clash != null && clash != ing) {
                view.showError("Another ingredient already uses that name.");
                return;
            }
            ing.setName(name);
        }
        String unit = view.readOptionalUnit(ing.getUnit());
        if (!unit.isEmpty()) {
            ing.setUnit(unit);
        }
        Double reorder = view.readOptionalReorderLevel(ing.getReorderLevel());
        if (reorder != null) {
            ing.setReorderLevel(reorder);
        }
        view.showSuccess("Ingredient updated.");
    }

    private void deleteIngredient() {
        view.displayIngredients(ingredients);
        IngredientModel ing = findById(view.readIngredientId());
        if (ing == null) {
            view.showError("No such ingredient.");
        } else if (usageChecker.test(ing.getIngredientId())) {
            view.showError("Cannot delete: this ingredient is used in a recipe. Remove it from the recipe first.");
        } else if (view.confirmDelete(ing.getName())) {
            ingredients.remove(ing);
            view.showSuccess("Ingredient deleted.");
        }
    }
}
