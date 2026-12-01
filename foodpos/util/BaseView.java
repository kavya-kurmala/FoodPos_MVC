package com.foodpos.util;

/** Common console helpers shared by all views. Views only print and read; they hold no business rules. */
public abstract class BaseView {

    protected final ConsoleInput input;

    protected BaseView(ConsoleInput input) {
        this.input = input;
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showSuccess(String message) {
        System.out.println("  [OK] " + message);
    }

    public void showError(String message) {
        System.out.println("  [!] " + message);
    }

    protected void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    protected String line(int width) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < width; i++) {
            sb.append('-');
        }
        return sb.toString();
    }

    /**
     * Prints a numbered menu (1..n) plus a "0" option and returns the chosen number.
     */
    protected int readMenuChoice(String menuTitle, String zeroLabel, String... options) {
        title(menuTitle);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        System.out.println("  0. " + zeroLabel);
        return input.readInt("Choose: ", 0, options.length);
    }

    protected String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }
}
