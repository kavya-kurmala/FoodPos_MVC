package com.foodpos.fooditem;

import com.foodpos.ingredient.IngredientController;
import com.foodpos.ingredient.IngredientModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Menu management: items, prices, availability and recipes. */
public class FoodItemController {

    private final List<FoodItemModel> items = new ArrayList<FoodItemModel>();
    private final FoodItemView view;
    private final IngredientController ingredients;
    private int nextId = 1;

    public FoodItemController(FoodItemView view, IngredientController ingredients) {
        this.view = view;
        this.ingredients = ingredients;
    }

    // ---- data access ----

    public List<FoodItemModel> getAll() {
        return Collections.unmodifiableList(items);
    }

    public void setAll(List<FoodItemModel> list) {
        items.clear();
        items.addAll(list);
        nextId = 1;
        for (FoodItemModel f : items) {
            nextId = Math.max(nextId, f.getItemId() + 1);
        }
    }

    public FoodItemModel add(String name, String category, double price) {
        FoodItemModel item = new FoodItemModel(nextId++, name, category, price);
        items.add(item);
        return item;
    }

    public FoodItemModel findById(int id) {
        for (FoodItemModel f : items) {
            if (f.getItemId() == id) {
                return f;
            }
        }
        return null;
    }

    private FoodItemModel findByName(String name) {
        for (FoodItemModel f : items) {
            if (f.getName().equalsIgnoreCase(name)) {
                return f;
            }
        }
        return null;
    }

    public List<FoodItemModel> getAvailable() {
        List<FoodItemModel> result = new ArrayList<FoodItemModel>();
        for (FoodItemModel f : items) {
            if (f.isAvailable()) {
                result.add(f);
            }
        }
        return result;
    }

    public boolean usesIngredient(int ingredientId) {
        for (FoodItemModel f : items) {
            if (f.usesIngredient(ingredientId)) {
                return true;
            }
        }
        return false;
    }

    /** Read-only menu shown to cashiers and during ordering. */
    public void showAvailableMenu() {
        view.displayItems("Menu", getAvailable());
    }

    // ---- management menu (ADMIN) ----

    public void run() {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice()) {
                case 1:
                    view.displayItems("All menu items", items);
                    break;
                case 2:
                    showAvailableMenu();
                    break;
                case 3:
                    search();
                    break;
                case 4:
                    addItem();
                    break;
                case 5:
                    updateItem();
                    break;
                case 6:
                    toggleAvailability();
                    break;
                case 7:
                    manageRecipe();
                    break;
                case 8:
                    deleteItem();
                    break;
                default:
                    running = false;
            }
        }
    }

    private FoodItemModel askForItem() {
        view.displayItems("All menu items", items);
        FoodItemModel item = findById(view.readItemId());
        if (item == null) {
            view.showError("No such item.");
        }
        return item;
    }

    private void search() {
        String text = view.readSearchText().toLowerCase();
        List<FoodItemModel> found = new ArrayList<FoodItemModel>();
        for (FoodItemModel f : items) {
            if (f.getName().toLowerCase().contains(text) || f.getCategory().toLowerCase().contains(text)) {
                found.add(f);
            }
        }
        view.displayItems("Search results", found);
    }

    private void addItem() {
        String name = view.readName();
        if (findByName(name) != null) {
            view.showError("An item with that name already exists.");
            return;
        }
        String category = view.readCategory();
        double price = view.readPrice();
        FoodItemModel item = add(name, category, price);
        view.showSuccess("Added item #" + item.getItemId() + ". Use 'Manage recipe' to link ingredients for stock tracking.");
    }

    private void updateItem() {
        FoodItemModel item = askForItem();
        if (item == null) {
            return;
        }
        String name = view.readOptionalName(item.getName());
        if (!name.isEmpty()) {
            FoodItemModel clash = findByName(name);
            if (clash != null && clash != item) {
                view.showError("Another item already uses that name.");
                return;
            }
            item.setName(name);
        }
        String category = view.readOptionalCategory(item.getCategory());
        if (!category.isEmpty()) {
            item.setCategory(category);
        }
        Double price = view.readOptionalPrice(item.getPrice());
        if (price != null) {
            item.setPrice(price);
        }
        view.showSuccess("Item updated.");
    }

    private void toggleAvailability() {
        FoodItemModel item = askForItem();
        if (item == null) {
            return;
        }
        item.setAvailable(!item.isAvailable());
        view.showSuccess(item.getName() + " is now " + (item.isAvailable() ? "available" : "unavailable") + ".");
    }

    private void deleteItem() {
        FoodItemModel item = askForItem();
        if (item != null && view.confirmDelete(item.getName())) {
            items.remove(item);
            view.showSuccess("Item deleted.");
        }
    }

    private void manageRecipe() {
        FoodItemModel item = askForItem();
        if (item == null) {
            return;
        }
        boolean running = true;
        while (running) {
            view.displayRecipe(item, ingredients.getAll());
            switch (view.readRecipeChoice()) {
                case 1:
                    view.displayIngredientChoices(ingredients.getAll());
                    IngredientModel ing = ingredients.findById(view.readIngredientId());
                    if (ing == null) {
                        view.showError("No such ingredient.");
                    } else {
                        item.setRecipeQuantity(ing.getIngredientId(), view.readQuantityPerPortion(ing.getUnit()));
                        view.showSuccess("Recipe updated.");
                    }
                    break;
                case 2:
                    if (item.removeRecipeIngredient(view.readIngredientId())) {
                        view.showSuccess("Ingredient removed from recipe.");
                    } else {
                        view.showError("That ingredient is not in this recipe.");
                    }
                    break;
                default:
                    running = false;
            }
        }
    }
}
