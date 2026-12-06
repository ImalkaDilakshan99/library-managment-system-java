
package com.library.presentation;

import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.presentation.librarian.BookManagementMenu;

public class LibrarianMenu {

    private final BookManagementMenu bookManagementMenu;

    public LibrarianMenu(BookManagementMenu bookManagementMenu) {
        if (bookManagementMenu == null) {
            throw new IllegalArgumentException("BookManagementMenu cannot be null.");
        }
        this.bookManagementMenu = bookManagementMenu;
    }

    public void display() {

        boolean running = true;

        while (running) {

            ConsoleUI.displayTitle("LIBRARIAN MENU");

            ConsoleUI.displayMenuOption("1.", "Book Management");
            ConsoleUI.displayMenuOption("2.", "Author Management");
            ConsoleUI.displayMenuOption("3.", "Category Management");
            ConsoleUI.displayMenuOption("4.", "Member Management");
            ConsoleUI.displayMenuOption("5.", "Loan Management");
            ConsoleUI.displayMenuOption("6.", "Fine Management");
            ConsoleUI.displayMenuOption("7.", "Reservation Management");
            ConsoleUI.displayMenuOption("0.", "Back to Main Menu");

            ConsoleUI.displaySeparator();

            int choice = ConsoleInput.getInt("Select an option: ");

            switch (choice) {

                case 1:
                    bookManagementMenu.display();
                    break;

                case 2:
                    ConsoleUI.showInfo("Author Management - Coming soon.");
                    break;

                case 3:
                    ConsoleUI.showInfo("Category Management - Coming soon.");
                    break;

                case 4:
                    ConsoleUI.showInfo("Member Management - Coming soon.");
                    break;

                case 5:
                    ConsoleUI.showInfo("Loan Management - Coming soon.");
                    break;

                case 6:
                    ConsoleUI.showInfo("Fine Management - Coming soon.");
                    break;

                case 7:
                    ConsoleUI.showInfo("Reservation Management - Coming soon.");
                    break;

                case 0:
                    running = false;
                    break;

                default:
                    ConsoleUI.showError("Invalid option!");
            }

            if (running) {
                ConsoleInput.pause();
            }
        }
    }
}
