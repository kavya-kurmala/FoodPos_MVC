package com.foodpos.admin;

import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;

import java.util.List;

public class AdminView extends BaseView {

    /** What the user picked on the main menu. */
    public enum Action { ORDERS, MENU, INVENTORY, CUSTOMERS, DISCOUNTS, PAYMENTS, USERS, PASSWORD, LOGOUT }

    public AdminView(ConsoleInput input) {
        super(input);
    }

    // ---- login ----

    /** Returns {username, password}, or null if the user typed 'exit'. */
    public String[] readLoginCredentials() {
        title("FoodPOS Login  (type 'exit' as username to quit)");
        String username = input.readLine("Username: ");
        if (username.equalsIgnoreCase("exit")) {
            return null;
        }
        String password = input.readPassword("Password: ");
        return new String[] {username, password};
    }

    public void showLoginSuccess(AdminModel user) {
        showSuccess("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
    }

    // ---- main menu ----

    public Action readMainMenuChoice(AdminModel user) {
        if (user.isAdmin()) {
            Action[] actions = {Action.ORDERS, Action.MENU, Action.INVENTORY, Action.CUSTOMERS,
                    Action.DISCOUNTS, Action.PAYMENTS, Action.USERS, Action.PASSWORD};
            int c = readMenuChoice("MAIN MENU - " + user.getUsername() + " (ADMIN)", "Logout",
                    "Orders & Billing", "Food Menu", "Inventory (Ingredients)", "Customers",
                    "Discounts", "Payments", "Users", "Change my password");
            return c == 0 ? Action.LOGOUT : actions[c - 1];
        }
        Action[] actions = {Action.ORDERS, Action.MENU, Action.CUSTOMERS, Action.PASSWORD};
        int c = readMenuChoice("MAIN MENU - " + user.getUsername() + " (CASHIER)", "Logout",
                "Orders & Billing", "View Menu", "Customers", "Change my password");
        return c == 0 ? Action.LOGOUT : actions[c - 1];
    }

    // ---- user management ----

    public int readUserMenuChoice() {
        return readMenuChoice("USER MANAGEMENT", "Back",
                "List users", "Add user", "Reset a user's password", "Delete user");
    }

    public void displayUsers(List<AdminModel> users) {
        title("Users");
        System.out.println(String.format("%-4s %-20s %-10s", "ID", "Username", "Role"));
        System.out.println(line(36));
        for (AdminModel u : users) {
            System.out.println(String.format("%-4d %-20s %-10s", u.getAdminId(), u.getUsername(), u.getRole()));
        }
    }

    public String readUsername() {
        return input.readRequired("New username: ");
    }

    public String readRole() {
        int c = readMenuChoice("Role", "Cancel", "ADMIN (full access)", "CASHIER (billing only)");
        if (c == 0) {
            return null;
        }
        return c == 1 ? AdminModel.ROLE_ADMIN : AdminModel.ROLE_CASHIER;
    }

    public int readUserId() {
        return input.readInt("User ID: ");
    }

    public String readCurrentPassword() {
        return input.readPassword("Current password: ");
    }

    /** Asks twice and enforces a minimum length. */
    public String readNewPassword() {
        while (true) {
            String p1 = input.readPassword("New password (min 6 chars): ");
            if (p1.length() < 6) {
                showError("Password must be at least 6 characters.");
                continue;
            }
            String p2 = input.readPassword("Confirm new password: ");
            if (!p1.equals(p2)) {
                showError("Passwords do not match.");
                continue;
            }
            return p1;
        }
    }

    public boolean confirmDeleteUser(String username) {
        return input.readYesNo("Delete user '" + username + "'?");
    }
}
