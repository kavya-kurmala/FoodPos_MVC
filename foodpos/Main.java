package com.foodpos;

import com.foodpos.admin.AdminController;
import com.foodpos.admin.AdminModel;
import com.foodpos.admin.AdminView;
import com.foodpos.customer.CustomerController;
import com.foodpos.customer.CustomerModel;
import com.foodpos.customer.CustomerView;
import com.foodpos.discount.DiscountController;
import com.foodpos.discount.DiscountModel;
import com.foodpos.discount.DiscountView;
import com.foodpos.fooditem.FoodItemController;
import com.foodpos.fooditem.FoodItemModel;
import com.foodpos.fooditem.FoodItemView;
import com.foodpos.ingredient.IngredientController;
import com.foodpos.ingredient.IngredientModel;
import com.foodpos.ingredient.IngredientView;
import com.foodpos.order.OrderController;
import com.foodpos.order.OrderModel;
import com.foodpos.order.OrderView;
import com.foodpos.payment.PaymentController;
import com.foodpos.payment.PaymentModel;
import com.foodpos.payment.PaymentView;
import com.foodpos.util.ConsoleInput;
import com.foodpos.util.DataStore;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Wires every Model/View/Controller together and runs the application.
 *
 *   View        -> reads/prints only (no rules)
 *   Model       -> data + business rules (no input/output)
 *   Controller  -> connects the two, owns the data lists
 */
public class Main {

    private static final String DATA_FILE = "foodpos-data.ser";

    private final DataStore store = new DataStore(DATA_FILE);

    private final AdminController admins;
    private final IngredientController ingredients;
    private final FoodItemController foods;
    private final CustomerController customers;
    private final DiscountController discounts;
    private final PaymentController payments;
    private final OrderController orders;

    public Main() {
        ConsoleInput input = new ConsoleInput();

        admins = new AdminController(new AdminView(input));
        ingredients = new IngredientController(new IngredientView(input));
        foods = new FoodItemController(new FoodItemView(input), ingredients);
        ingredients.setUsageChecker(new java.util.function.Predicate<Integer>() {
            @Override
            public boolean test(Integer ingredientId) {
                return foods.usesIngredient(ingredientId);
            }
        });
        customers = new CustomerController(new CustomerView(input));
        discounts = new DiscountController(new DiscountView(input));
        payments = new PaymentController(new PaymentView(input));
        orders = new OrderController(new OrderView(input), foods, customers, discounts, ingredients, payments);
    }

    public static void main(String[] args) {
        new Main().start();
    }

    private void start() {
        System.out.println("==========================================");
        System.out.println("            FOOD POS  (MVC)               ");
        System.out.println("==========================================");
        loadOrSeed();
        try {
            while (true) {
                AdminModel user = admins.login();
                if (user == null) {
                    break;
                }
                runSession(user);
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        } finally {
            saveData();
        }
        System.out.println("Goodbye!");
    }

    private void runSession(AdminModel user) {
        boolean running = true;
        while (running) {
            switch (admins.chooseAction(user)) {
                case ORDERS:
                    orders.run(user.isAdmin());
                    break;
                case MENU:
                    if (user.isAdmin()) {
                        foods.run();
                    } else {
                        foods.showAvailableMenu();
                    }
                    break;
                case INVENTORY:
                    ingredients.run();
                    break;
                case CUSTOMERS:
                    customers.run(user.isAdmin());
                    break;
                case DISCOUNTS:
                    discounts.run();
                    break;
                case PAYMENTS:
                    payments.run();
                    break;
                case USERS:
                    admins.manageUsers(user);
                    break;
                case PASSWORD:
                    admins.changePassword(user);
                    break;
                default:
                    running = false;
            }
            saveData();      // everything is saved after each menu action
        }
    }

    // ---- persistence ----

    private void saveData() {
        HashMap<String, Serializable> data = new HashMap<String, Serializable>();
        data.put("admins", new ArrayList<AdminModel>(admins.getAll()));
        data.put("ingredients", new ArrayList<IngredientModel>(ingredients.getAll()));
        data.put("foods", new ArrayList<FoodItemModel>(foods.getAll()));
        data.put("customers", new ArrayList<CustomerModel>(customers.getAll()));
        data.put("discounts", new ArrayList<DiscountModel>(discounts.getAll()));
        data.put("orders", new ArrayList<OrderModel>(orders.getAll()));
        data.put("payments", new ArrayList<PaymentModel>(payments.getAll()));
        try {
            store.save(data);
        } catch (IOException e) {
            System.out.println("  [!] Could not save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadOrSeed() {
        if (store.exists()) {
            try {
                HashMap<String, Serializable> data = store.load();
                admins.setAll((List<AdminModel>) data.get("admins"));
                ingredients.setAll((List<IngredientModel>) data.get("ingredients"));
                foods.setAll((List<FoodItemModel>) data.get("foods"));
                customers.setAll((List<CustomerModel>) data.get("customers"));
                discounts.setAll((List<DiscountModel>) data.get("discounts"));
                orders.setAll((List<OrderModel>) data.get("orders"));
                payments.setAll((List<PaymentModel>) data.get("payments"));
                if (!admins.isEmpty()) {
                    System.out.println("Loaded saved data from " + DATA_FILE);
                    return;
                }
            } catch (Exception e) {
                System.out.println("  [!] Saved data could not be read (" + e.getMessage() + ").");
                try {
                    store.backupCorruptFile();
                    System.out.println("  The old file was kept as " + DATA_FILE + ".bak");
                } catch (IOException ignored) {
                    // nothing more we can do
                }
            }
        }
        seedSampleData();
    }

    /** First run only: a ready-to-use menu, stock, discounts and two staff accounts. */
    private void seedSampleData() {
        admins.addUser("admin", "admin123", AdminModel.ROLE_ADMIN);
        admins.addUser("cashier", "cashier123", AdminModel.ROLE_CASHIER);

        IngredientModel flour = ingredients.add("Flour", 25, "kg", 5);
        IngredientModel cheese = ingredients.add("Cheese", 15, "kg", 3);
        IngredientModel sauce = ingredients.add("Tomato Sauce", 10, "l", 2);
        IngredientModel chicken = ingredients.add("Chicken", 12, "kg", 3);
        IngredientModel rice = ingredients.add("Rice", 30, "kg", 5);
        IngredientModel potato = ingredients.add("Potatoes", 20, "kg", 4);
        IngredientModel oil = ingredients.add("Cooking Oil", 15, "l", 3);
        IngredientModel coffee = ingredients.add("Coffee Powder", 5, "kg", 1);
        IngredientModel milk = ingredients.add("Milk", 30, "l", 5);
        IngredientModel buns = ingredients.add("Burger Buns", 60, "pcs", 10);
        IngredientModel cola = ingredients.add("Cola Cans", 48, "pcs", 10);

        FoodItemModel pizza = foods.add("Margherita Pizza", "Pizza", 249);
        pizza.setRecipeQuantity(flour.getIngredientId(), 0.25);
        pizza.setRecipeQuantity(cheese.getIngredientId(), 0.15);
        pizza.setRecipeQuantity(sauce.getIngredientId(), 0.10);

        FoodItemModel burger = foods.add("Chicken Burger", "Burgers", 179);
        burger.setRecipeQuantity(buns.getIngredientId(), 1);
        burger.setRecipeQuantity(chicken.getIngredientId(), 0.15);
        burger.setRecipeQuantity(cheese.getIngredientId(), 0.03);

        FoodItemModel fries = foods.add("French Fries", "Snacks", 99);
        fries.setRecipeQuantity(potato.getIngredientId(), 0.25);
        fries.setRecipeQuantity(oil.getIngredientId(), 0.05);

        FoodItemModel biryani = foods.add("Chicken Biryani", "Main Course", 229);
        biryani.setRecipeQuantity(rice.getIngredientId(), 0.25);
        biryani.setRecipeQuantity(chicken.getIngredientId(), 0.20);
        biryani.setRecipeQuantity(oil.getIngredientId(), 0.05);

        FoodItemModel latte = foods.add("Cafe Latte", "Beverages", 119);
        latte.setRecipeQuantity(coffee.getIngredientId(), 0.02);
        latte.setRecipeQuantity(milk.getIngredientId(), 0.20);

        FoodItemModel soda = foods.add("Cola", "Beverages", 49);
        soda.setRecipeQuantity(cola.getIngredientId(), 1);

        discounts.add("WELCOME10", "10% off orders above Rs. 200", 10, 200, LocalDate.now().plusYears(1));
        discounts.add("FESTIVE20", "20% off orders above Rs. 500", 20, 500, LocalDate.now().plusYears(1));

        System.out.println("First run: sample data created.");
        System.out.println("  Admin   -> username: admin    password: admin123");
        System.out.println("  Cashier -> username: cashier  password: cashier123");
        System.out.println("  (change these from 'Change my password' / 'Users')");
    }
}
