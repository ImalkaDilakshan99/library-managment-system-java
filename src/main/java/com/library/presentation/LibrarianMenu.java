
package com.library.presentation;

import java.util.Scanner;

public class LibrarianMenu {

    private final Scanner scanner;

    public LibrarianMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void display() {

        boolean running = true;

        while (running) {

            System.out.println("\n====================================");
            System.out.println("            LIBRARIAN MENU");
            System.out.println("====================================");
            System.out.println("1. Add Book");
            System.out.println("2. Update Book");
            System.out.println("3. Remove Book");
            System.out.println("4. Search Books");
            System.out.println("5. View All Books");
            System.out.println("6. Manage Borrowing");
            System.out.println("7. View Overdue Books");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    System.out.println("Add Book selected.");
                    break;

                case "2":
                    System.out.println("Update Book selected.");
                    break;

                case "3":
                    System.out.println("Remove Book selected.");
                    break;

                case "4":
                    System.out.println("Search Books selected.");
                    break;

                case "5":
                    System.out.println("View All Books selected.");
                    break;

                case "6":
                    System.out.println("Manage Borrowing selected.");
                    break;

                case "7":
                    System.out.println("View Overdue Books selected.");
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
