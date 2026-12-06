
package com.library.presentation;

import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;

public class MainMenu {

    private final MemberMenu memberMenu;
    private final LibrarianMenu librarianMenu;

    public MainMenu(
            MemberMenu memberMenu,
            LibrarianMenu librarianMenu) {

        this.memberMenu = memberMenu;
        this.librarianMenu = librarianMenu;
    }

    public void display() {

        boolean running = true;

        while (running) {

            ConsoleUI.displayHeader();

            System.out.println("\nMAIN MENU");

            ConsoleUI.displayMenuOption("1.", "Member");
            ConsoleUI.displayMenuOption("2.", "Librarian");
            ConsoleUI.displayMenuOption("0.", "Exit");

            ConsoleUI.displaySeparator();

            int choice = ConsoleInput.getInt("Select your role: ");

            switch (choice) {

                case 1:
                    memberMenu.display();
                    break;

                case 2:
                    librarianMenu.display();
                    break;

                case 0:
                    ConsoleUI.showInfo(
                            "Thank you for using Library Management System."
                    );
                    running = false;
                    break;

                default:
                    ConsoleUI.showError(
                            "Invalid selection! Please try again."
                    );
            }
        }
    }
}
