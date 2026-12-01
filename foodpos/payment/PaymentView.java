package com.foodpos.payment;

import com.foodpos.order.OrderItemModel;
import com.foodpos.order.OrderModel;
import com.foodpos.util.BaseView;
import com.foodpos.util.ConsoleInput;
import com.foodpos.util.Money;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class PaymentView extends BaseView {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PaymentView(ConsoleInput input) {
        super(input);
    }

    public int readMenuChoice() {
        return readMenuChoice("PAYMENTS", "Back",
                "View all payments", "Find payment by order ID", "Daily collection summary");
    }

    /** Returns null when the cashier cancels. */
    public PaymentModel.Method readPaymentMethod(double amount) {
        int c = readMenuChoice("PAYMENT - amount due " + Money.format(amount), "Cancel payment",
                "Cash", "Card", "UPI");
        switch (c) {
            case 1:
                return PaymentModel.Method.CASH;
            case 2:
                return PaymentModel.Method.CARD;
            case 3:
                return PaymentModel.Method.UPI;
            default:
                return null;
        }
    }

    /** Returns null when the cashier enters 0 to cancel. */
    public Double readAmountTendered(double due) {
        double v = input.readDouble("Cash received (0 to cancel): ", 0.0);
        return v == 0.0 ? null : Double.valueOf(v);
    }

    /** Blank = cancel. */
    public String readReference(PaymentModel.Method method) {
        return input.readLine(method + " transaction reference (Enter to cancel): ");
    }

    public int readOrderId() {
        return input.readInt("Order ID: ");
    }

    public LocalDate readDate() {
        LocalDate d = input.readOptionalDate("Date yyyy-MM-dd (Enter for today): ");
        return d == null ? LocalDate.now() : d;
    }

    public void displayPayments(List<PaymentModel> payments) {
        title("Payments");
        if (payments.isEmpty()) {
            showMessage("  (no payments recorded)");
            return;
        }
        System.out.println(String.format("%-4s %-6s %-16s %-6s %12s  %-9s %s",
                "ID", "Order", "Date", "Method", "Amount", "Status", "Reference"));
        System.out.println(line(76));
        for (PaymentModel p : payments) {
            System.out.println(String.format("%-4d %-6d %-16s %-6s %12.2f  %-9s %s",
                    p.getPaymentId(), p.getOrderId(), p.getPaymentDate().format(DATE_TIME), p.getMethod(),
                    p.getAmount(), p.getStatus(), p.getReference() == null ? "" : p.getReference()));
        }
    }

    public void displayCollectionSummary(LocalDate date, Map<PaymentModel.Method, Double> totals) {
        title("Collection summary - " + date);
        double sum = 0;
        for (Map.Entry<PaymentModel.Method, Double> e : totals.entrySet()) {
            System.out.println(String.format("  %-6s %s", e.getKey(), Money.format(e.getValue())));
            sum += e.getValue();
        }
        System.out.println(line(30));
        System.out.println(String.format("  %-6s %s", "TOTAL", Money.format(sum)));
    }

    public void displayReceipt(OrderModel order, PaymentModel payment) {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("                 FOOD POS                 ");
        System.out.println("               TAX RECEIPT                ");
        System.out.println("==========================================");
        System.out.println(String.format("Receipt #%d   Order #%d", payment.getPaymentId(), order.getOrderId()));
        System.out.println("Date    : " + payment.getPaymentDate().format(DATE_TIME));
        System.out.println("Customer: " + order.getCustomerName());
        System.out.println("------------------------------------------");
        for (OrderItemModel i : order.getItems()) {
            System.out.println(String.format("%-22s %3d x %7.2f %8.2f",
                    truncate(i.getName(), 22), i.getQuantity(), i.getUnitPrice(), i.getLineTotal()));
        }
        System.out.println("------------------------------------------");
        System.out.println(String.format("%-32s %9.2f", "Subtotal", order.calculateSubtotal()));
        if (order.getDiscountAmount() > 0) {
            System.out.println(String.format("%-32s %9.2f", "Discount (" + order.getDiscountCode() + ")",
                    -order.getDiscountAmount()));
        }
        if (order.getLoyaltyPointsRedeemed() > 0) {
            System.out.println(String.format("%-32s %9.2f", "Loyalty points", -(double) order.getLoyaltyPointsRedeemed()));
        }
        System.out.println(String.format("%-32s %9.2f", "Tax (" + (int) (OrderModel.TAX_RATE * 100) + "%)", order.calculateTax()));
        System.out.println(String.format("%-32s %9.2f", "TOTAL", order.calculateTotal()));
        System.out.println("------------------------------------------");
        System.out.println("Paid by : " + payment.getMethod()
                + (payment.getReference() != null ? " (ref " + payment.getReference() + ")" : ""));
        if (payment.getMethod() == PaymentModel.Method.CASH) {
            System.out.println(String.format("Received: %.2f   Change: %.2f",
                    payment.getAmountTendered(), payment.getChangeReturned()));
        }
        if (order.getLoyaltyPointsEarned() > 0) {
            System.out.println("Loyalty points earned: " + order.getLoyaltyPointsEarned());
        }
        System.out.println("==========================================");
        System.out.println("          Thank you! Visit again.         ");
        System.out.println("==========================================");
    }
}
