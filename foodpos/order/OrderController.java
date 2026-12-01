package com.foodpos.order;

import com.foodpos.customer.CustomerController;
import com.foodpos.customer.CustomerModel;
import com.foodpos.discount.DiscountController;
import com.foodpos.discount.DiscountModel;
import com.foodpos.fooditem.FoodItemController;
import com.foodpos.fooditem.FoodItemModel;
import com.foodpos.ingredient.IngredientController;
import com.foodpos.payment.PaymentController;
import com.foodpos.payment.PaymentModel;
import com.foodpos.util.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The heart of the POS: builds orders, applies discounts and loyalty points,
 * takes payment, deducts ingredient stock, and handles cancellation/refunds and sales reports.
 */
public class OrderController {

    private final List<OrderModel> orders = new ArrayList<OrderModel>();
    private final OrderView view;
    private final FoodItemController foods;
    private final CustomerController customers;
    private final DiscountController discounts;
    private final IngredientController ingredients;
    private final PaymentController payments;
    private int nextId = 1;

    public OrderController(OrderView view, FoodItemController foods, CustomerController customers,
                           DiscountController discounts, IngredientController ingredients,
                           PaymentController payments) {
        this.view = view;
        this.foods = foods;
        this.customers = customers;
        this.discounts = discounts;
        this.ingredients = ingredients;
        this.payments = payments;
    }

    // ---- data access ----

    public List<OrderModel> getAll() {
        return Collections.unmodifiableList(orders);
    }

    public void setAll(List<OrderModel> list) {
        orders.clear();
        orders.addAll(list);
        nextId = 1;
        for (OrderModel o : orders) {
            nextId = Math.max(nextId, o.getOrderId() + 1);
        }
    }

    private OrderModel findById(int id) {
        for (OrderModel o : orders) {
            if (o.getOrderId() == id) {
                return o;
            }
        }
        return null;
    }

    // ---- menu ----

    public void run(boolean isAdmin) {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice(isAdmin)) {
                case 1:
                    newOrder();
                    break;
                case 2:
                    payPendingOrder();
                    break;
                case 3:
                    view.displayOrders("All orders", orders);
                    break;
                case 4:
                    showOrder();
                    break;
                case 5:
                    showCustomerOrders();
                    break;
                case 6:
                    cancelOrder();
                    break;
                case 7:
                    salesReport();
                    break;
                default:
                    running = false;
            }
        }
    }

    // ---- new order ----

    private void newOrder() {
        CustomerModel customer = selectCustomer();
        OrderModel order = new OrderModel(nextId,
                customer == null ? 0 : customer.getCustomerId(),
                customer == null ? "Walk-in" : customer.getName());
        if (!buildCart(order)) {
            view.showMessage("Order discarded.");
            return;
        }
        nextId++;
        orders.add(order);
        checkout(order, true);
    }

    /** Returns null for a walk-in customer. */
    private CustomerModel selectCustomer() {
        String phone = view.readCustomerPhone();
        if (phone.isEmpty()) {
            return null;
        }
        CustomerModel existing = customers.findByPhone(phone);
        if (existing != null) {
            view.showMessage("  Customer: " + existing.getName() + " (" + existing.getLoyaltyPoints() + " points)");
            return existing;
        }
        return view.askRegister(phone) ? customers.registerWithPhone(phone) : null;
    }

    /** Returns true when the cashier proceeds to checkout with a non-empty cart. */
    private boolean buildCart(OrderModel order) {
        while (true) {
            switch (view.readCartChoice(order)) {
                case 1:
                    addToCart(order);
                    break;
                case 2:
                    removeFromCart(order);
                    break;
                case 3:
                    view.displayCart(order);
                    break;
                case 4:
                    if (order.isEmpty()) {
                        view.showError("The cart is empty.");
                    } else {
                        return true;
                    }
                    break;
                default:
                    return false;
            }
        }
    }

    private void addToCart(OrderModel order) {
        foods.showAvailableMenu();
        int id = view.readFoodItemId();
        if (id == 0) {
            return;
        }
        FoodItemModel food = foods.findById(id);
        if (food == null || !food.isAvailable()) {
            view.showError("That item is not available.");
            return;
        }
        int qty = view.readQuantity();
        Map<Integer, Double> needed = requiredFor(order);
        merge(needed, food.getRequiredIngredients(qty));
        if (!ingredients.hasStockFor(needed)) {
            view.showError("Not enough ingredients in stock for " + qty + " x " + food.getName() + ".");
            return;
        }
        order.addItem(food, qty);
        view.showSuccess("Added " + qty + " x " + food.getName());
    }

    private void removeFromCart(OrderModel order) {
        if (order.isEmpty()) {
            view.showError("The cart is empty.");
            return;
        }
        view.displayCart(order);
        int id = view.readRemoveItemId();
        if (id != 0) {
            if (order.removeItem(id)) {
                view.showSuccess("Item removed.");
            } else {
                view.showError("That item is not in the cart.");
            }
        }
    }

    // ---- checkout ----

    /**
     * @param applyAdjustments true for a fresh order (offer discount code and loyalty redemption);
     *                         false when paying an already-saved order.
     */
    private void checkout(OrderModel order, boolean applyAdjustments) {
        if (applyAdjustments) {
            applyDiscountStep(order);
            applyLoyaltyStep(order);
        }
        view.displayBill(order);
        if (view.askPayNow()) {
            pay(order);
        } else {
            view.showMessage("Order #" + order.getOrderId() + " saved as OPEN. Pay it later from the Orders menu.");
        }
    }

    private void applyDiscountStep(OrderModel order) {
        if (!view.askApplyDiscount()) {
            return;
        }
        DiscountModel discount = discounts.findByCode(view.readDiscountCode());
        if (discount == null) {
            view.showError("Invalid discount code.");
            return;
        }
        double subtotal = order.calculateSubtotal();
        String problem = discount.getInapplicableReason(subtotal, LocalDate.now());
        if (problem != null) {
            view.showError(problem);
            return;
        }
        order.applyDiscount(discount.getCode(), discount.calculateDiscount(subtotal));
        view.showSuccess("Discount " + discount.getCode() + " applied: -" + Money.format(order.getDiscountAmount()));
    }

    private void applyLoyaltyStep(OrderModel order) {
        CustomerModel customer = customers.findById(order.getCustomerId());
        if (customer == null || customer.getLoyaltyPoints() <= 0) {
            return;
        }
        int maxUsable = (int) Math.min(customer.getLoyaltyPoints(),
                Math.floor(order.calculateSubtotal() - order.getDiscountAmount()));
        if (maxUsable <= 0 || !view.askRedeemPoints(customer.getLoyaltyPoints(), maxUsable)) {
            return;
        }
        int points = view.readPointsToRedeem(maxUsable);
        if (points > 0 && customer.redeemLoyaltyPoints(points)) {
            order.setLoyaltyPointsRedeemed(points);
            view.showSuccess(points + " points redeemed: -" + Money.format(points));
        }
    }

    private void pay(OrderModel order) {
        Map<Integer, Double> needed = requiredFor(order);
        if (!ingredients.hasStockFor(needed)) {
            view.showError("Not enough ingredient stock to complete this order right now.");
            return;
        }
        PaymentModel payment = payments.collectPayment(order);
        if (payment == null) {
            view.showMessage("Payment cancelled. Order #" + order.getOrderId() + " stays OPEN.");
            return;
        }
        ingredients.consume(needed);
        CustomerModel customer = customers.findById(order.getCustomerId());
        int earned = customer == null ? 0 : (int) (order.calculateTotal() / 10);   // 1 point per Rs. 10
        order.markPaid(earned);
        if (customer != null) {
            customer.addLoyaltyPoints(earned);
        }
        payments.showReceipt(order, payment);
    }

    private void payPendingOrder() {
        List<OrderModel> open = new ArrayList<OrderModel>();
        for (OrderModel o : orders) {
            if (o.getStatus() == OrderModel.Status.OPEN) {
                open.add(o);
            }
        }
        view.displayOrders("Pending (open) orders", open);
        if (open.isEmpty()) {
            return;
        }
        OrderModel order = findById(view.readOrderId());
        if (order == null || order.getStatus() != OrderModel.Status.OPEN) {
            view.showError("That is not an open order.");
            return;
        }
        checkout(order, false);
    }

    // ---- lookup ----

    private void showOrder() {
        OrderModel order = findById(view.readOrderId());
        if (order == null) {
            view.showError("No such order.");
        } else {
            view.displayOrderDetails(order);
        }
    }

    private void showCustomerOrders() {
        String phone = view.readCustomerPhone();
        CustomerModel customer = customers.findByPhone(phone);
        if (customer == null) {
            view.showError("No customer with that phone number.");
            return;
        }
        List<OrderModel> mine = new ArrayList<OrderModel>();
        for (OrderModel o : orders) {
            if (o.getCustomerId() == customer.getCustomerId()) {
                mine.add(o);
            }
        }
        view.displayOrders("Orders of " + customer.getName(), mine);
    }

    // ---- cancel / refund (ADMIN) ----

    private void cancelOrder() {
        OrderModel order = findById(view.readOrderId());
        if (order == null) {
            view.showError("No such order.");
            return;
        }
        if (order.getStatus() == OrderModel.Status.CANCELLED) {
            view.showError("That order is already cancelled.");
            return;
        }
        if (!view.confirmCancel(order)) {
            return;
        }
        boolean wasPaid = order.getStatus() == OrderModel.Status.PAID;
        CustomerModel customer = customers.findById(order.getCustomerId());
        PaymentModel refund = null;
        if (wasPaid) {
            refund = payments.refundForOrder(order.getOrderId());
            ingredients.restore(requiredFor(order));
            if (customer != null) {
                customer.removeLoyaltyPoints(order.getLoyaltyPointsEarned());
            }
        }
        if (customer != null) {
            customer.addLoyaltyPoints(order.getLoyaltyPointsRedeemed());   // give back redeemed points
        }
        order.cancel();
        if (wasPaid) {
            view.showRefund(order, refund);
        } else {
            view.showSuccess("Order cancelled.");
        }
    }

    // ---- sales report (ADMIN) ----

    private void salesReport() {
        LocalDate date = view.readReportDate();
        int count = 0;
        double revenue = 0;
        double tax = 0;
        double discountTotal = 0;
        Map<String, Integer> sold = new LinkedHashMap<String, Integer>();
        for (OrderModel o : orders) {
            if (o.getStatus() != OrderModel.Status.PAID || !o.getOrderDate().toLocalDate().equals(date)) {
                continue;
            }
            count++;
            revenue += o.calculateTotal();
            tax += o.calculateTax();
            discountTotal += o.getDiscountAmount() + o.getLoyaltyPointsRedeemed();
            for (OrderItemModel line : o.getItems()) {
                Integer old = sold.get(line.getName());
                sold.put(line.getName(), (old == null ? 0 : old) + line.getQuantity());
            }
        }
        view.displaySalesReport(date, count, Money.round(revenue), Money.round(tax), Money.round(discountTotal),
                topFive(sold), payments.totalsByMethod(date));
    }

    private Map<String, Integer> topFive(Map<String, Integer> sold) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<Map.Entry<String, Integer>>(sold.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue() - a.getValue();
            }
        });
        Map<String, Integer> top = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < Math.min(5, entries.size()); i++) {
            top.put(entries.get(i).getKey(), entries.get(i).getValue());
        }
        return top;
    }

    // ---- ingredient requirements ----

    /** Total ingredients needed to prepare everything currently in the order. */
    private Map<Integer, Double> requiredFor(OrderModel order) {
        Map<Integer, Double> needed = new LinkedHashMap<Integer, Double>();
        for (OrderItemModel line : order.getItems()) {
            FoodItemModel food = foods.findById(line.getFoodItemId());
            if (food != null) {
                merge(needed, food.getRequiredIngredients(line.getQuantity()));
            }
        }
        return needed;
    }

    private void merge(Map<Integer, Double> target, Map<Integer, Double> extra) {
        for (Map.Entry<Integer, Double> e : extra.entrySet()) {
            Double old = target.get(e.getKey());
            target.put(e.getKey(), (old == null ? 0.0 : old) + e.getValue());
        }
    }
}
