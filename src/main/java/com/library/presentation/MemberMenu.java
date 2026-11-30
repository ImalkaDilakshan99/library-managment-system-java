
package com.library.presentation;

import java.util.Scanner;

public class MemberMenu {

    private final Scanner scanner;

    public MemberMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void display() {

        boolean running = true;

        while (running) {

            System.out.println("\n====================================");
            System.out.println("             MEMBER MENU");
            System.out.println("====================================");
            System.out.println("1. Search Books");
            System.out.println("2. View Available Books");
            System.out.println("3. Borrow a Book");
            System.out.println("4. Return a Book");
            System.out.println("5. Renew a Borrowed Book");
            System.out.println("6. View Borrowing History");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    System.out.println("Search Books selected.");
                    break;

                case "2":
                    System.out.println("View Available Books selected.");
                    break;

                case "3":
                    System.out.println("Borrow a Book selected.");
                    break;

                case "4":
                    System.out.println("Return a Book selected.");
                    break;

                case "5":
                    System.out.println("Renew a Borrowed Book selected.");
                    break;

                case "6":
                    System.out.println("View Borrowing History selected.");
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
