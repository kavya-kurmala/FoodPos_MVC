package com.foodpos.customer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustomerController {

    private final List<CustomerModel> customers = new ArrayList<CustomerModel>();
    private final CustomerView view;
    private int nextId = 1;

    public CustomerController(CustomerView view) {
        this.view = view;
    }

    // ---- data access ----

    public List<CustomerModel> getAll() {
        return Collections.unmodifiableList(customers);
    }

    public void setAll(List<CustomerModel> list) {
        customers.clear();
        customers.addAll(list);
        nextId = 1;
        for (CustomerModel c : customers) {
            nextId = Math.max(nextId, c.getCustomerId() + 1);
        }
    }

    public CustomerModel add(String name, String phone, String email) {
        CustomerModel c = new CustomerModel(nextId++, name, phone, email);
        customers.add(c);
        return c;
    }

    /** Returns null for id 0 (walk-in) or an unknown id. */
    public CustomerModel findById(int id) {
        for (CustomerModel c : customers) {
            if (c.getCustomerId() == id) {
                return c;
            }
        }
        return null;
    }

    public CustomerModel findByPhone(String phone) {
        for (CustomerModel c : customers) {
            if (c.getPhone().equals(phone)) {
                return c;
            }
        }
        return null;
    }

    /** Quick registration during billing: the phone is already known, so only name/email are asked. */
    public CustomerModel registerWithPhone(String phone) {
        CustomerModel c = add(view.readName(), phone, view.readEmail());
        view.showSuccess("Customer #" + c.getCustomerId() + " registered.");
        return c;
    }

    // ---- menu ----

    public void run(boolean isAdmin) {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice(isAdmin)) {
                case 1:
                    view.displayCustomers(customers);
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    search();
                    break;
                case 4:
                    update();
                    break;
                case 5:
                    delete();
                    break;
                default:
                    running = false;
            }
        }
    }

    private void register() {
        String phone = view.readPhone();
        if (findByPhone(phone) != null) {
            view.showError("A customer with that phone number already exists.");
            return;
        }
        registerWithPhone(phone);
    }

    private void search() {
        String text = view.readSearchText().toLowerCase();
        List<CustomerModel> found = new ArrayList<CustomerModel>();
        for (CustomerModel c : customers) {
            if (c.getName().toLowerCase().contains(text) || c.getPhone().contains(text)) {
                found.add(c);
            }
        }
        view.displayCustomers(found);
    }

    private CustomerModel askForCustomer() {
        view.displayCustomers(customers);
        CustomerModel c = findById(view.readCustomerId());
        if (c == null) {
            view.showError("No such customer.");
        }
        return c;
    }

    private void update() {
        CustomerModel c = askForCustomer();
        if (c == null) {
            return;
        }
        String name = view.readOptionalName(c.getName());
        if (!name.isEmpty()) {
            c.setName(name);
        }
        String phone = view.readOptionalPhone(c.getPhone());
        if (!phone.isEmpty() && !phone.equals(c.getPhone())) {
            if (findByPhone(phone) != null) {
                view.showError("Another customer already has that phone number.");
                return;
            }
            c.setPhone(phone);
        }
        String email = view.readOptionalEmail(c.getEmail());
        if (!email.isEmpty()) {
            c.setEmail(email);
        }
        view.showSuccess("Customer updated.");
    }

    private void delete() {
        CustomerModel c = askForCustomer();
        if (c != null && view.confirmDelete(c.getName())) {
            customers.remove(c);
            view.showSuccess("Customer deleted (their past orders keep the name).");
        }
    }
}
