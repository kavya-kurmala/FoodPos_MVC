package com.foodpos.payment;

import com.foodpos.util.Money;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PaymentModel implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Method { CASH, CARD, UPI }

    public enum Status { PENDING, SUCCESS, REFUNDED }

    private final int paymentId;
    private final int orderId;
    private final double amount;
    private final Method method;
    private Status status;
    private double amountTendered;
    private double changeReturned;
    private String reference;
    private LocalDateTime paymentDate;

    public PaymentModel(int paymentId, int orderId, double amount, Method method) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = Status.PENDING;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public Method getMethod() {
        return method;
    }

    public Status getStatus() {
        return status;
    }

    public double getAmountTendered() {
        return amountTendered;
    }

    public double getChangeReturned() {
        return changeReturned;
    }

    public String getReference() {
        return reference;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    /**
     * Cash needs tendered >= amount (change is calculated).
     * Card / UPI need a transaction reference.
     * Returns true and marks the payment SUCCESS when accepted.
     */
    public boolean process(double tendered, String transactionReference) {
        if (status != Status.PENDING) {
            return false;
        }
        if (method == Method.CASH) {
            if (tendered + 1e-9 < amount) {
                return false;
            }
            this.amountTendered = tendered;
            this.changeReturned = Money.round(tendered - amount);
        } else {
            if (transactionReference == null || transactionReference.trim().isEmpty()) {
                return false;
            }
            this.reference = transactionReference.trim();
            this.amountTendered = amount;
        }
        this.status = Status.SUCCESS;
        this.paymentDate = LocalDateTime.now();
        return true;
    }

    /** Only a successful payment can be refunded. */
    public boolean refund() {
        if (status != Status.SUCCESS) {
            return false;
        }
        status = Status.REFUNDED;
        return true;
    }
}
