package com.foodpos.util;

public final class Money {

    private Money() {
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static String format(double value) {
        return String.format("Rs. %,.2f", value);
    }
}
