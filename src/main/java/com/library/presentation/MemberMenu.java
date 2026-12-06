
package com.library.presentation;

import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;

public class MemberMenu {

    public void display() {

        boolean running = true;

        while (running) {

            ConsoleUI.displayTitle("MEMBER MENU");

            ConsoleUI.displayMenuOption("1.", "Search Books");
            ConsoleUI.displayMenuOption("2.", "View Available Books");
            ConsoleUI.displayMenuOption("3.", "Borrow Book");
            ConsoleUI.displayMenuOption("4.", "Return Book");
            ConsoleUI.displayMenuOption("5.", "Renew Loan");
            ConsoleUI.displayMenuOption("6.", "Reserve Book");
            ConsoleUI.displayMenuOption("7.", "View Borrowing History");
            ConsoleUI.displayMenuOption("8.", "View Fines");
            ConsoleUI.displayMenuOption("0.", "Back to Main Menu");

            ConsoleUI.displaySeparator();

            int choice = ConsoleInput.getInt("Select an option: ");

            switch (choice) {

                case 1:
                    ConsoleUI.showInfo("Search Books - Coming soon.");
                    break;

                case 2:
                    ConsoleUI.showInfo("Available Books - Coming soon.");
                    break;

                case 3:
                    ConsoleUI.showInfo("Borrow Book - Coming soon.");
                    break;

                case 4:
                    ConsoleUI.showInfo("Return Book - Coming soon.");
                    break;

                case 5:
                    ConsoleUI.showInfo("Renew Loan - Coming soon.");
                    break;

                case 6:
                    ConsoleUI.showInfo("Reserve Book - Coming soon.");
                    break;

                case 7:
                    ConsoleUI.showInfo("Borrowing History - Coming soon.");
                    break;

                case 8:
                    ConsoleUI.showInfo("View Fines - Coming soon.");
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
