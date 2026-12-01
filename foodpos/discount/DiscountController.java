package com.foodpos.discount;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DiscountController {

    private final List<DiscountModel> discounts = new ArrayList<DiscountModel>();
    private final DiscountView view;
    private int nextId = 1;

    public DiscountController(DiscountView view) {
        this.view = view;
    }

    // ---- data access ----

    public List<DiscountModel> getAll() {
        return Collections.unmodifiableList(discounts);
    }

    public void setAll(List<DiscountModel> list) {
        discounts.clear();
        discounts.addAll(list);
        nextId = 1;
        for (DiscountModel d : discounts) {
            nextId = Math.max(nextId, d.getDiscountId() + 1);
        }
    }

    public DiscountModel add(String code, String description, double percentage, double minOrder, LocalDate validUntil) {
        DiscountModel d = new DiscountModel(nextId++, code, description, percentage, minOrder, validUntil);
        discounts.add(d);
        return d;
    }

    public DiscountModel findByCode(String code) {
        for (DiscountModel d : discounts) {
            if (d.getCode().equalsIgnoreCase(code)) {
                return d;
            }
        }
        return null;
    }

    private DiscountModel findById(int id) {
        for (DiscountModel d : discounts) {
            if (d.getDiscountId() == id) {
                return d;
            }
        }
        return null;
    }

    // ---- menu ----

    public void run() {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice()) {
                case 1:
                    view.displayDiscounts(discounts, LocalDate.now());
                    break;
                case 2:
                    addDiscount();
                    break;
                case 3:
                    toggleActive();
                    break;
                case 4:
                    deleteDiscount();
                    break;
                default:
                    running = false;
            }
        }
    }

    private void addDiscount() {
        String code = view.readCode();
        if (findByCode(code) != null) {
            view.showError("That code already exists.");
            return;
        }
        String description = view.readDescription();
        double percentage = view.readPercentage();
        double minOrder = view.readMinOrderAmount();
        LocalDate validUntil = view.readValidUntil();
        if (validUntil.isBefore(LocalDate.now())) {
            view.showError("The expiry date is already in the past.");
            return;
        }
        DiscountModel d = add(code, description, percentage, minOrder, validUntil);
        view.showSuccess("Discount " + d.getCode() + " created.");
    }

    private DiscountModel askForDiscount() {
        view.displayDiscounts(discounts, LocalDate.now());
        DiscountModel d = findById(view.readDiscountId());
        if (d == null) {
            view.showError("No such discount.");
        }
        return d;
    }

    private void toggleActive() {
        DiscountModel d = askForDiscount();
        if (d != null) {
            d.setActive(!d.isActive());
            view.showSuccess(d.getCode() + " is now " + (d.isActive() ? "active" : "inactive") + ".");
        }
    }

    private void deleteDiscount() {
        DiscountModel d = askForDiscount();
        if (d != null && view.confirmDelete(d.getCode())) {
            discounts.remove(d);
            view.showSuccess("Discount deleted.");
        }
    }
}
