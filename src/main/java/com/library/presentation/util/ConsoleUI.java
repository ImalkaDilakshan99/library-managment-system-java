
package com.library.presentation.util;

import com.library.exception.BookNotAvailableException;
import com.library.exception.LoanLimitExceededException;
import java.sql.SQLException;

public class ConsoleUI {

    private static final String LINE =
            "==================================================";

    private ConsoleUI() {
        // Utility class
    }

    @FunctionalInterface
    public interface SqlOperation {
        void run() throws SQLException;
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

    /**
     * Executes a console operation and translates service/database exceptions into
     * user-friendly messages without exposing stack traces or credentials.
     */
    public static void runSafely(SqlOperation operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException
                | BookNotAvailableException
                | LoanLimitExceededException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showSqlError(e);
        } catch (IllegalStateException e) {
            if (e.getCause() instanceof SQLException sqlException) {
                showSqlError(sqlException);
            } else {
                showError("An unexpected application error occurred. Please try again.");
            }
        }
    }

    private static void showSqlError(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("23")) {
            showError("Operation violates a database constraint (duplicate value or referenced record).");
        } else {
            showError("A database error occurred. Please check the database connection and try again.");
        }
    }
}
