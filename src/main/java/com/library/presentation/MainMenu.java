
package com.library.presentation;

import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;

    private final MemberMenu memberMenu;
    private final LibrarianMenu librarianMenu;

    public MainMenu(Scanner scanner) {

        this.scanner = scanner;

        this.memberMenu = new MemberMenu(scanner);
        this.librarianMenu = new LibrarianMenu(scanner);
    }

    public void display() {

        boolean running = true;

        while (running) {

            System.out.println("\n====================================");
            System.out.println("       LIBRARY MANAGEMENT SYSTEM");
            System.out.println("====================================");
            System.out.println("1. Member");
            System.out.println("2. Librarian");
            System.out.println("0. Exit");
            System.out.print("Select your role: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    memberMenu.display();
                    break;

                case "2":
                    librarianMenu.display();
                    break;

                case "0":
                    System.out.println("Exiting application...");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
