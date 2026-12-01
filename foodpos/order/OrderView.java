package com.foodpos.order;

import com.foodpos.payment.PaymentModel;
import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;
import com.foodpos.util.Money;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class OrderView extends BaseView {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public OrderView(ConsoleInput input) {
        super(input);
    }

    // ---- menus ----

    public int readMenuChoice(boolean isAdmin) {
        if (isAdmin) {
            return readMenuChoice("ORDERS & BILLING", "Back",
                    "New order", "Pay a pending order", "View all orders", "Find order by ID",
                    "Orders of a customer", "Cancel / refund order", "Sales report");
        }
        return readMenuChoice("ORDERS & BILLING", "Back",
                "New order", "Pay a pending order", "View all orders", "Find order by ID",
                "Orders of a customer");
    }

    public int readCartChoice(OrderModel order) {
        showMessage(String.format("%n  Cart: %d line(s), subtotal %s",
                order.getItems().size(), Money.format(order.calculateSubtotal())));
        return readMenuChoice("ORDER #" + order.getOrderId() + " - CART", "Cancel this order",
                "Add item", "Remove item", "View cart", "Proceed to checkout");
    }

    // ---- reading input ----

    /** Blank = walk-in customer. */
    public String readCustomerPhone() {
        return input.readOptionalPhone("Customer phone (Enter for walk-in): ");
    }

    public boolean askRegister(String phone) {
        return input.readYesNo("No customer with " + phone + ". Register now?");
    }

    public int readFoodItemId() {
        return input.readInt("Item ID to add (0 to go back): ");
    }

    public int readRemoveItemId() {
        return input.readInt("Item ID to remove (0 to go back): ");
    }

    public int readQuantity() {
        return input.readInt("Quantity: ", 1, 100);
    }

    public int readOrderId() {
        return input.readInt("Order ID: ");
    }

    public boolean askApplyDiscount() {
        return input.readYesNo("Apply a discount code?");
    }

    public String readDiscountCode() {
        return input.readRequired("Discount code: ");
    }

    public boolean askRedeemPoints(int available, int maxUsable) {
        return input.readYesNo("Customer has " + available + " loyalty points (1 point = Rs. 1, up to "
                + maxUsable + " usable). Redeem?");
    }

    public int readPointsToRedeem(int max) {
        return input.readInt("Points to redeem (0-" + max + "): ", 0, max);
    }

    public boolean askPayNow() {
        return input.readYesNo("Take payment now?");
    }

    public boolean confirmCancel(OrderModel order) {
        return input.readYesNo("Cancel order #" + order.getOrderId() + " (" + order.getStatus() + ")?");
    }

    /** Blank = today. */
    public LocalDate readReportDate() {
        LocalDate d = input.readOptionalDate("Report date yyyy-MM-dd (Enter for today): ");
        return d == null ? LocalDate.now() : d;
    }

    // ---- displays ----

    public void displayCart(OrderModel order) {
        title("Cart - Order #" + order.getOrderId());
        if (order.isEmpty()) {
            showMessage("  (empty)");
            return;
        }
        printItems(order);
        System.out.println(line(54));
        System.out.println(String.format("%-40s %12s", "Subtotal", Money.format(order.calculateSubtotal())));
    }

    public void displayBill(OrderModel order) {
        title("BILL - Order #" + order.getOrderId());
        System.out.println("Customer: " + order.getCustomerName());
        printItems(order);
        printTotals(order);
    }

    public void displayOrders(String heading, List<OrderModel> orders) {
        title(heading);
        if (orders.isEmpty()) {
            showMessage("  (no orders found)");
            return;
        }
        System.out.println(String.format("%-6s %-16s %-18s %6s %12s  %s",
                "Order", "Date", "Customer", "Items", "Total", "Status"));
        System.out.println(line(70));
        for (OrderModel o : orders) {
            int qty = 0;
            for (OrderItemModel i : o.getItems()) {
                qty += i.getQuantity();
            }
            System.out.println(String.format("%-6d %-16s %-18s %6d %12.2f  %s",
                    o.getOrderId(), o.getOrderDate().format(DATE_TIME), truncate(o.getCustomerName(), 18),
                    qty, o.calculateTotal(), o.getStatus()));
        }
    }

    public void displayOrderDetails(OrderModel order) {
        title("Order #" + order.getOrderId() + " [" + order.getStatus() + "]");
        System.out.println("Date    : " + order.getOrderDate().format(DATE_TIME));
        System.out.println("Customer: " + order.getCustomerName());
        printItems(order);
        printTotals(order);
        if (order.getLoyaltyPointsEarned() > 0) {
            System.out.println("Loyalty points earned: " + order.getLoyaltyPointsEarned());
        }
    }

    public void showRefund(OrderModel order, PaymentModel payment) {
        title("REFUND - Order #" + order.getOrderId());
        if (payment != null) {
            System.out.println("Refund " + Money.format(payment.getAmount()) + " via " + payment.getMethod());
        }
        showSuccess("Order cancelled. Stock restored.");
    }

    public void displaySalesReport(LocalDate date, int orderCount, double revenue, double tax, double discounts,
                                   Map<String, Integer> topItems, Map<PaymentModel.Method, Double> byMethod) {
        title("SALES REPORT - " + date);
        System.out.println(String.format("Paid orders        : %d", orderCount));
        System.out.println(String.format("Total sales        : %s", Money.format(revenue)));
        System.out.println(String.format("  of which tax     : %s", Money.format(tax)));
        System.out.println(String.format("Discounts given    : %s", Money.format(discounts)));
        System.out.println("Collected by method:");
        for (Map.Entry<PaymentModel.Method, Double> e : byMethod.entrySet()) {
            System.out.println(String.format("  %-6s %s", e.getKey(), Money.format(e.getValue())));
        }
        System.out.println("Top-selling items:");
        if (topItems.isEmpty()) {
            System.out.println("  (no sales)");
        }
        for (Map.Entry<String, Integer> e : topItems.entrySet()) {
            System.out.println(String.format("  %-24s x %d", e.getKey(), e.getValue()));
        }
    }

    // ---- helpers ----

    private void printItems(OrderModel order) {
        System.out.println(String.format("%-4s %-24s %5s %9s %12s", "ID", "Item", "Qty", "Price", "Amount"));
        System.out.println(line(58));
        for (OrderItemModel i : order.getItems()) {
            System.out.println(String.format("%-4d %-24s %5d %9.2f %12.2f",
                    i.getFoodItemId(), truncate(i.getName(), 24), i.getQuantity(), i.getUnitPrice(), i.getLineTotal()));
        }
    }

    private void printTotals(OrderModel order) {
        System.out.println(line(58));
        System.out.println(String.format("%-44s %12.2f", "Subtotal", order.calculateSubtotal()));
        if (order.getDiscountAmount() > 0) {
            System.out.println(String.format("%-44s %12.2f", "Discount (" + order.getDiscountCode() + ")",
                    -order.getDiscountAmount()));
        }
        if (order.getLoyaltyPointsRedeemed() > 0) {
            System.out.println(String.format("%-44s %12.2f", "Loyalty points redeemed",
                    -(double) order.getLoyaltyPointsRedeemed()));
        }
        System.out.println(String.format("%-44s %12.2f", "Tax (" + (int) (OrderModel.TAX_RATE * 100) + "%)",
                order.calculateTax()));
        System.out.println(String.format("%-44s %12.2f", "TOTAL", order.calculateTotal()));
    }
}
