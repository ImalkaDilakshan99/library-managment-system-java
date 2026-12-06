
package com.library.presentation.util;

public class ConsoleUI {

    private static final String LINE =
            "==================================================";

    private ConsoleUI() {
        // Utility class
    }

    // Display application header
    public static void displayHeader() {
        System.out.println("\n" + LINE);
        System.out.println("          LIBRARY MANAGEMENT SYSTEM");
        System.out.println(LINE);
    }

    // Display menu title
    public static void displayTitle(String title) {
        System.out.println("\n" + LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    // Display menu options
    public static void displayMenuOption(String option, String description) {
        System.out.printf("  %-5s %s%n", option, description);
    }

    // Display success message
    public static void showSuccess(String message) {
        System.out.println("\n[SUCCESS] " + message);
    }

    // Display error message
    public static void showError(String message) {
        System.out.println("\n[ERROR] " + message);
    }

    // Display information message
    public static void showInfo(String message) {
        System.out.println("\n[INFO] " + message);
    }

    // Display separator
    public static void displaySeparator() {
        System.out.println(LINE);
    }

    // Display welcome message
    public static void displayWelcome(String name) {
        System.out.println("\nWelcome, " + name + "!");
    }
}
