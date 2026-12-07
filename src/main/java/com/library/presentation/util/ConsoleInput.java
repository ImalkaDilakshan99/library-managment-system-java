
package com.library.presentation.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {

    private static final Scanner scanner = new Scanner(System.in);

    private ConsoleInput() {
        // Utility class
    }

    public static String getString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public static String getRequiredString(String message) {
        while (true) {
            String value = getString(message);
            if (!value.isBlank()) {
                return value;
            }
            ConsoleUI.showError("This field cannot be empty.");
        }
    }

    public static int getInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleUI.showError("Invalid input! Please enter a valid number.");
            }
        }
    }

    public static int getPositiveInt(String message) {
        while (true) {
            int value = getInt(message);
            if (value > 0) {
                return value;
            }
            ConsoleUI.showError("Please enter a number greater than zero.");
        }
    }

    public static double getDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleUI.showError("Invalid input! Please enter a valid number.");
            }
        }
    }

    public static BigDecimal getBigDecimal(String message) {
        while (true) {
            String input = getString(message);
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                ConsoleUI.showError("Invalid amount! Please enter a valid numeric value.");
            }
        }
    }

    public static LocalDate getOptionalDate(String message) {
        while (true) {
            String input = getString(message);
            if (input.isBlank()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                ConsoleUI.showError("Invalid date format! Please use YYYY-MM-DD.");
            }
        }
    }

    public static boolean confirm(String message) {
        String response = getString(message + " (y/N): ");
        return response.equalsIgnoreCase("y") || response.equalsIgnoreCase("yes");
    }

    public static void pause() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
