package com.foodpos.admin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Handles login, user accounts and password changes. */
public class AdminController {

    private final List<AdminModel> admins = new ArrayList<AdminModel>();
    private final AdminView view;
    private int nextId = 1;

    public AdminController(AdminView view) {
        this.view = view;
    }

    // ---- data access ----

    public List<AdminModel> getAll() {
        return Collections.unmodifiableList(admins);
    }

    public void setAll(List<AdminModel> list) {
        admins.clear();
        admins.addAll(list);
        nextId = 1;
        for (AdminModel a : admins) {
            nextId = Math.max(nextId, a.getAdminId() + 1);
        }
    }

    public boolean isEmpty() {
        return admins.isEmpty();
    }

    public AdminModel addUser(String username, String password, String role) {
        AdminModel user = new AdminModel(nextId++, username, password, role);
        admins.add(user);
        return user;
    }

    public AdminModel findByUsername(String username) {
        for (AdminModel a : admins) {
            if (a.getUsername().equalsIgnoreCase(username)) {
                return a;
            }
        }
        return null;
    }

    private AdminModel findById(int id) {
        for (AdminModel a : admins) {
            if (a.getAdminId() == id) {
                return a;
            }
        }
        return null;
    }

    // ---- login / menu ----

    /** Keeps asking until valid credentials are given. Returns null if the user chooses to exit. */
    public AdminModel login() {
        while (true) {
            String[] credentials = view.readLoginCredentials();
            if (credentials == null) {
                return null;
            }
            AdminModel user = findByUsername(credentials[0]);
            if (user != null && user.checkPassword(credentials[1])) {
                view.showLoginSuccess(user);
                return user;
            }
            view.showError("Invalid username or password.");
        }
    }

    public AdminView.Action chooseAction(AdminModel user) {
        return view.readMainMenuChoice(user);
    }

    // ---- passwords ----

    public void changePassword(AdminModel user) {
        if (!user.checkPassword(view.readCurrentPassword())) {
            view.showError("Current password is incorrect.");
            return;
        }
        user.setPassword(view.readNewPassword());
        view.showSuccess("Password changed.");
    }

    // ---- user management (ADMIN only) ----

    public void manageUsers(AdminModel current) {
        boolean running = true;
        while (running) {
            switch (view.readUserMenuChoice()) {
                case 1:
                    view.displayUsers(admins);
                    break;
                case 2:
                    createUser();
                    break;
                case 3:
                    resetPassword();
                    break;
                case 4:
                    deleteUser(current);
                    break;
                default:
                    running = false;
            }
        }
    }

    private void createUser() {
        String username = view.readUsername();
        if (findByUsername(username) != null) {
            view.showError("That username is already taken.");
            return;
        }
        String role = view.readRole();
        if (role == null) {
            return;
        }
        String password = view.readNewPassword();
        AdminModel user = addUser(username, password, role);
        view.showSuccess("User '" + user.getUsername() + "' created as " + role + ".");
    }

    private void resetPassword() {
        view.displayUsers(admins);
        AdminModel target = findById(view.readUserId());
        if (target == null) {
            view.showError("No such user.");
            return;
        }
        target.setPassword(view.readNewPassword());
        view.showSuccess("Password reset for " + target.getUsername() + ".");
    }

    private void deleteUser(AdminModel current) {
        view.displayUsers(admins);
        AdminModel target = findById(view.readUserId());
        if (target == null) {
            view.showError("No such user.");
        } else if (target == current) {
            view.showError("You cannot delete the account you are logged in with.");
        } else if (view.confirmDeleteUser(target.getUsername())) {
            admins.remove(target);
            view.showSuccess("User deleted.");
        }
    }
}
