package com.foodpos.discount;

import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;

import java.time.LocalDate;
import java.util.List;

public class DiscountView extends BaseView {

    public DiscountView(ConsoleInput input) {
        super(input);
    }

    public int readMenuChoice() {
        return readMenuChoice("DISCOUNTS", "Back",
                "View all discounts", "Add discount", "Activate / deactivate", "Delete discount");
    }

    public void displayDiscounts(List<DiscountModel> list, LocalDate today) {
        title("Discounts");
        if (list.isEmpty()) {
            showMessage("  (no discounts yet)");
            return;
        }
        System.out.println(String.format("%-4s %-12s %-30s %6s %10s %-11s %s",
                "ID", "Code", "Description", "Off %", "Min order", "Valid until", "Status"));
        System.out.println(line(86));
        for (DiscountModel d : list) {
            String status = !d.isActive() ? "Inactive" : (d.isExpired(today) ? "Expired" : "Active");
            System.out.println(String.format("%-4d %-12s %-30s %6.1f %10.2f %-11s %s",
                    d.getDiscountId(), d.getCode(), truncate(d.getDescription(), 30), d.getPercentage(),
                    d.getMinOrderAmount(), d.getValidUntil(), status));
        }
    }

    public int readDiscountId() {
        return input.readInt("Discount ID: ");
    }

    public String readCode() {
        return input.readRequired("Code (e.g. SAVE10): ");
    }

    public String readDescription() {
        return input.readRequired("Description: ");
    }

    public double readPercentage() {
        while (true) {
            double p = input.readDouble("Percentage off (1-100): ", 1.0);
            if (p <= 100) {
                return p;
            }
            showError("Percentage cannot exceed 100.");
        }
    }

    public double readMinOrderAmount() {
        return input.readDouble("Minimum order amount (0 for none): ", 0.0);
    }

    public LocalDate readValidUntil() {
        return input.readDate("Valid until (yyyy-MM-dd): ");
    }

    public boolean confirmDelete(String code) {
        return input.readYesNo("Delete discount '" + code + "'?");
    }
}
