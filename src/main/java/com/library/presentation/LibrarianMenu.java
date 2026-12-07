
package com.library.presentation;

import com.library.presentation.librarian.AuthorManagementMenu;
import com.library.presentation.librarian.BookCopyManagementMenu;
import com.library.presentation.librarian.BookManagementMenu;
import com.library.presentation.librarian.CategoryManagementMenu;
import com.library.presentation.librarian.FineManagementMenu;
import com.library.presentation.librarian.LoanManagementMenu;
import com.library.presentation.librarian.MemberManagementMenu;
import com.library.presentation.librarian.ReservationManagementMenu;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;

public class LibrarianMenu {

    private final BookManagementMenu bookManagementMenu;
    private final AuthorManagementMenu authorManagementMenu;
    private final CategoryManagementMenu categoryManagementMenu;
    private final BookCopyManagementMenu bookCopyManagementMenu;
    private final MemberManagementMenu memberManagementMenu;
    private final LoanManagementMenu loanManagementMenu;
    private final FineManagementMenu fineManagementMenu;
    private final ReservationManagementMenu reservationManagementMenu;

    public LibrarianMenu(
            BookManagementMenu bookManagementMenu,
            AuthorManagementMenu authorManagementMenu,
            CategoryManagementMenu categoryManagementMenu,
            BookCopyManagementMenu bookCopyManagementMenu,
            MemberManagementMenu memberManagementMenu,
            LoanManagementMenu loanManagementMenu,
            FineManagementMenu fineManagementMenu,
            ReservationManagementMenu reservationManagementMenu) {
        if (bookManagementMenu == null
                || authorManagementMenu == null
                || categoryManagementMenu == null
                || bookCopyManagementMenu == null
                || memberManagementMenu == null
                || loanManagementMenu == null
                || fineManagementMenu == null
                || reservationManagementMenu == null) {
            throw new IllegalArgumentException("All librarian management menus are required.");
        }
        this.bookManagementMenu = bookManagementMenu;
        this.authorManagementMenu = authorManagementMenu;
        this.categoryManagementMenu = categoryManagementMenu;
        this.bookCopyManagementMenu = bookCopyManagementMenu;
        this.memberManagementMenu = memberManagementMenu;
        this.loanManagementMenu = loanManagementMenu;
        this.fineManagementMenu = fineManagementMenu;
        this.reservationManagementMenu = reservationManagementMenu;
    }

    public void display() {

        boolean running = true;

        while (running) {

            ConsoleUI.displayTitle("LIBRARIAN MENU");

            ConsoleUI.displayMenuOption("1.", "Book Management");
            ConsoleUI.displayMenuOption("2.", "Author Management");
            ConsoleUI.displayMenuOption("3.", "Category Management");
            ConsoleUI.displayMenuOption("4.", "Book Copy Management");
            ConsoleUI.displayMenuOption("5.", "Member Management");
            ConsoleUI.displayMenuOption("6.", "Loan Management");
            ConsoleUI.displayMenuOption("7.", "Fine Management");
            ConsoleUI.displayMenuOption("8.", "Reservation Management");
            ConsoleUI.displayMenuOption("0.", "Back to Main Menu");

            ConsoleUI.displaySeparator();

            int choice = ConsoleInput.getInt("Select an option: ");

            switch (choice) {
                case 1 -> bookManagementMenu.display();
                case 2 -> authorManagementMenu.display();
                case 3 -> categoryManagementMenu.display();
                case 4 -> bookCopyManagementMenu.display();
                case 5 -> memberManagementMenu.display();
                case 6 -> loanManagementMenu.display();
                case 7 -> fineManagementMenu.display();
                case 8 -> reservationManagementMenu.display();
                case 0 -> running = false;
                default -> {
                    ConsoleUI.showError("Invalid option! Choose 0 through 8.");
                    ConsoleInput.pause();
                }
            }
        }
    }
}
