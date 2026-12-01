package com.foodpos.util;

import java.io.Console;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Single place that talks to the keyboard. Every View uses this class,
 * so Models and Controllers never touch System.in.
 * Throws NoSuchElementException when the input stream is closed.
 */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public ConsoleInput() {
        this(new Scanner(System.in));
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readRequired(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  [!] Value cannot be empty.");
        }
    }

    public String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(prompt);
            if (chars == null) {
                throw new java.util.NoSuchElementException("Input closed");
            }
            return new String(chars);
        }
        return readLine(prompt);
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
                System.out.println("  [!] Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a whole number.");
            }
        }
    }

    public int readInt(String prompt) {
        return readInt(prompt, 0, Integer.MAX_VALUE);
    }

    public double readDouble(String prompt, double min) {
        while (true) {
            Double v = parseDouble(readLine(prompt));
            if (v == null) {
                System.out.println("  [!] Please enter a valid number.");
            } else if (v < min) {
                System.out.println("  [!] Value must be at least " + min + ".");
            } else {
                return v;
            }
        }
    }

    /** Returns null when the user just presses Enter (meaning "keep current value"). */
    public Double readOptionalDouble(String prompt, double min) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return null;
            }
            Double v = parseDouble(s);
            if (v != null && v >= min) {
                return v;
            }
            System.out.println("  [!] Enter a valid number (minimum " + min + ") or press Enter to skip.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) {
                return true;
            }
            if (s.equals("n") || s.equals("no")) {
                return false;
            }
            System.out.println("  [!] Please answer y or n.");
        }
    }

    /** Date in yyyy-MM-dd format. */
    public LocalDate readDate(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  [!] Use the format yyyy-MM-dd (example 2026-12-31).");
            }
        }
    }

    /** Returns null for blank input. */
    public LocalDate readOptionalDate(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  [!] Use the format yyyy-MM-dd or press Enter.");
            }
        }
    }

    public String readPhone(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.matches("\\d{10}")) {
                return s;
            }
            System.out.println("  [!] Phone number must be exactly 10 digits.");
        }
    }

    /** Blank means "no phone / skip". */
    public String readOptionalPhone(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty() || s.matches("\\d{10}")) {
                return s;
            }
            System.out.println("  [!] Phone number must be exactly 10 digits (or press Enter).");
        }
    }

    public String readOptionalEmail(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty() || s.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                return s;
            }
            System.out.println("  [!] That does not look like a valid email (or press Enter to skip).");
        }
    }

    private static Double parseDouble(String s) {
        try {
            double v = Double.parseDouble(s);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
