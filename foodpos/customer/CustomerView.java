package com.foodpos.customer;

import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;

import java.util.List;

public class CustomerView extends BaseView {

    public CustomerView(ConsoleInput input) {
        super(input);
    }

    public int readMenuChoice(boolean isAdmin) {
        if (isAdmin) {
            return readMenuChoice("CUSTOMERS", "Back",
                    "View all customers", "Register customer", "Search customer",
                    "Update customer", "Delete customer");
        }
        return readMenuChoice("CUSTOMERS", "Back",
                "View all customers", "Register customer", "Search customer", "Update customer");
    }

    public void displayCustomers(List<CustomerModel> customers) {
        title("Customers");
        if (customers.isEmpty()) {
            showMessage("  (no customers found)");
            return;
        }
        System.out.println(String.format("%-4s %-20s %-12s %-26s %7s", "ID", "Name", "Phone", "Email", "Points"));
        System.out.println(line(74));
        for (CustomerModel c : customers) {
            System.out.println(String.format("%-4d %-20s %-12s %-26s %7d",
                    c.getCustomerId(), truncate(c.getName(), 20), c.getPhone(),
                    truncate(c.getEmail(), 26), c.getLoyaltyPoints()));
        }
    }

    public int readCustomerId() {
        return input.readInt("Customer ID: ");
    }

    public String readName() {
        return input.readRequired("Customer name: ");
    }

    public String readPhone() {
        return input.readPhone("Phone (10 digits): ");
    }

    public String readEmail() {
        return input.readOptionalEmail("Email (optional): ");
    }

    public String readSearchText() {
        return input.readRequired("Search by name or phone: ");
    }

    public String readOptionalName(String current) {
        return input.readLine("New name [" + current + "]: ");
    }

    public String readOptionalPhone(String current) {
        return input.readOptionalPhone("New phone [" + current + "]: ");
    }

    public String readOptionalEmail(String current) {
        return input.readOptionalEmail("New email [" + current + "]: ");
    }

    public boolean confirmDelete(String name) {
        return input.readYesNo("Delete customer '" + name + "'?");
    }
}
