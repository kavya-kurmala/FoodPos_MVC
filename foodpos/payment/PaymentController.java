package com.foodpos.payment;

import com.foodpos.order.OrderModel;
import com.foodpos.util.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Collects payments, issues receipts, handles refunds and payment reports. */
public class PaymentController {

    private final List<PaymentModel> payments = new ArrayList<PaymentModel>();
    private final PaymentView view;
    private int nextId = 1;

    public PaymentController(PaymentView view) {
        this.view = view;
    }

    // ---- data access ----

    public List<PaymentModel> getAll() {
        return Collections.unmodifiableList(payments);
    }

    public void setAll(List<PaymentModel> list) {
        payments.clear();
        payments.addAll(list);
        nextId = 1;
        for (PaymentModel p : payments) {
            nextId = Math.max(nextId, p.getPaymentId() + 1);
        }
    }

    public PaymentModel findByOrder(int orderId) {
        PaymentModel found = null;
        for (PaymentModel p : payments) {
            if (p.getOrderId() == orderId) {
                found = p;            // latest payment wins
            }
        }
        return found;
    }

    // ---- used by the order flow ----

    /**
     * Asks how the customer pays and records the payment once it succeeds.
     * Returns null if the cashier cancels (nothing is recorded).
     */
    public PaymentModel collectPayment(OrderModel order) {
        double amount = order.calculateTotal();
        PaymentModel.Method method = view.readPaymentMethod(amount);
        if (method == null) {
            return null;
        }
        PaymentModel payment = new PaymentModel(nextId, order.getOrderId(), amount, method);
        while (true) {
            boolean accepted;
            if (method == PaymentModel.Method.CASH) {
                Double tendered = view.readAmountTendered(amount);
                if (tendered == null) {
                    return null;
                }
                accepted = payment.process(tendered, null);
                if (!accepted) {
                    view.showError("Cash received is less than the amount due (" + Money.format(amount) + ").");
                }
            } else {
                String reference = view.readReference(method);
                if (reference.isEmpty()) {
                    return null;
                }
                accepted = payment.process(0, reference);
            }
            if (accepted) {
                break;
            }
        }
        nextId++;
        payments.add(payment);
        return payment;
    }

    public void showReceipt(OrderModel order, PaymentModel payment) {
        view.displayReceipt(order, payment);
    }

    /** Refunds the successful payment of an order. Returns it, or null if there was none. */
    public PaymentModel refundForOrder(int orderId) {
        for (int i = payments.size() - 1; i >= 0; i--) {
            PaymentModel p = payments.get(i);
            if (p.getOrderId() == orderId && p.refund()) {
                return p;
            }
        }
        return null;
    }

    /** Money actually kept (refunded payments excluded) for one day, per method. */
    public Map<PaymentModel.Method, Double> totalsByMethod(LocalDate date) {
        Map<PaymentModel.Method, Double> totals = new EnumMap<PaymentModel.Method, Double>(PaymentModel.Method.class);
        for (PaymentModel.Method m : PaymentModel.Method.values()) {
            totals.put(m, 0.0);
        }
        for (PaymentModel p : payments) {
            if (p.getStatus() == PaymentModel.Status.SUCCESS && p.getPaymentDate().toLocalDate().equals(date)) {
                totals.put(p.getMethod(), Money.round(totals.get(p.getMethod()) + p.getAmount()));
            }
        }
        return totals;
    }

    // ---- menu ----

    public void run() {
        boolean running = true;
        while (running) {
            switch (view.readMenuChoice()) {
                case 1:
                    view.displayPayments(payments);
                    break;
                case 2:
                    findPayment();
                    break;
                case 3:
                    LocalDate date = view.readDate();
                    view.displayCollectionSummary(date, totalsByMethod(date));
                    break;
                default:
                    running = false;
            }
        }
    }

    private void findPayment() {
        int orderId = view.readOrderId();
        List<PaymentModel> found = new ArrayList<PaymentModel>();
        for (PaymentModel p : payments) {
            if (p.getOrderId() == orderId) {
                found.add(p);
            }
        }
        view.displayPayments(found);
    }
}
