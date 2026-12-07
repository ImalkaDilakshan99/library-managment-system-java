package com.library.presentation.librarian;

import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.CopyStatus;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.BookCopyService;
import com.library.service.BookService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian book copy management operations. */
public class BookCopyManagementMenu {

    private final BookCopyService bookCopyService;
    private final BookService bookService;

    public BookCopyManagementMenu(BookCopyService bookCopyService, BookService bookService) {
        if (bookCopyService == null || bookService == null) {
            throw new IllegalArgumentException("BookCopyService and BookService are required.");
        }
        this.bookCopyService = bookCopyService;
        this.bookService = bookService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("BOOK COPY MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Add Book Copies");
            ConsoleUI.displayMenuOption("2.", "View All Book Copies");
            ConsoleUI.displayMenuOption("3.", "Search Copies by Book");
            ConsoleUI.displayMenuOption("4.", "View Copy by ID");
            ConsoleUI.displayMenuOption("5.", "Update Copy Status");
            ConsoleUI.displayMenuOption("6.", "Remove Book Copy");
            ConsoleUI.displayMenuOption("7.", "Check Book Availability");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::addBookCopies);
                case 2 -> ConsoleUI.runSafely(() -> showCopies(bookCopyService.getAllBookCopies()));
                case 3 -> ConsoleUI.runSafely(this::searchCopiesByBook);
                case 4 -> ConsoleUI.runSafely(this::viewCopyById);
                case 5 -> ConsoleUI.runSafely(this::updateCopyStatus);
                case 6 -> ConsoleUI.runSafely(this::removeBookCopy);
                case 7 -> ConsoleUI.runSafely(this::checkBookAvailability);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 7.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void addBookCopies() throws SQLException {
        Book book = chooseBook();
        if (book == null) {
            return;
        }

        int quantity = ConsoleInput.getPositiveInt("Number of copies to add: ");
        CopyStatus status = chooseStatus(CopyStatus.AVAILABLE);

        for (int i = 0; i < quantity; i++) {
            String copyId = "COPY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            BookCopy copy = new BookCopy(copyId, book, status);
            bookCopyService.addBookCopy(copy);
            System.out.printf("  Created Copy ID: %s (%s)%n", copyId, status);
        }
        ConsoleUI.showSuccess(quantity + " copy/copies added for \"" + book.getTitle() + "\".");
    }

    private void searchCopiesByBook() throws SQLException {
        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        Optional<Book> book = bookService.getBookById(bookId);
        if (book.isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + bookId + ".");
            return;
        }
        List<BookCopy> copies = bookCopyService.getCopiesByBookId(bookId);
        int availableCount = bookCopyService.getAvailableCopyCount(bookId);
        ConsoleUI.showInfo(String.format("Book: %s | Total Copies: %d | Available: %d",
                book.get().getTitle(), copies.size(), availableCount));
        showCopies(copies);
    }

    private void viewCopyById() throws SQLException {
        String copyId = ConsoleInput.getRequiredString("Copy ID: ");
        Optional<BookCopy> result = bookCopyService.getBookCopyById(copyId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book copy found with ID " + copyId + ".");
        } else {
            ConsoleUI.displaySeparator();
            showCopy(result.get());
        }
    }

    private void updateCopyStatus() throws SQLException {
        String copyId = ConsoleInput.getRequiredString("Copy ID to update: ");
        Optional<BookCopy> result = bookCopyService.getBookCopyById(copyId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book copy found with ID " + copyId + ".");
            return;
        }

        BookCopy copy = result.get();
        ConsoleUI.displaySeparator();
        showCopy(copy);
        CopyStatus newStatus = chooseStatus(copy.getStatus());
        copy.setStatus(newStatus);

        if (bookCopyService.updateBookCopy(copy)) {
            ConsoleUI.showSuccess("Book copy status updated to " + newStatus + ".");
        } else {
            ConsoleUI.showError("Book copy could not be updated.");
        }
    }

    private void removeBookCopy() throws SQLException {
        String copyId = ConsoleInput.getRequiredString("Copy ID to remove: ");
        Optional<BookCopy> result = bookCopyService.getBookCopyById(copyId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book copy found with ID " + copyId + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showCopy(result.get());
        if (!ConsoleInput.confirm("Remove this book copy?")) {
            ConsoleUI.showInfo("Removal cancelled.");
            return;
        }

        try {
            if (bookCopyService.deleteBookCopy(copyId)) {
                ConsoleUI.showSuccess("Book copy removed.");
            } else {
                ConsoleUI.showError("Book copy could not be removed.");
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                ConsoleUI.showError("This copy cannot be removed because loan records reference it.");
            } else {
                throw e;
            }
        }
    }

    private void checkBookAvailability() throws SQLException {
        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        Optional<Book> book = bookService.getBookById(bookId);
        if (book.isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + bookId + ".");
            return;
        }
        int availableCount = bookCopyService.getAvailableCopyCount(bookId);
        boolean hasAvailable = bookCopyService.hasAvailableCopies(bookId);
        ConsoleUI.showInfo(String.format("Book: %s (%s) | Available: %s (%d copies available)",
                book.get().getTitle(), bookId, hasAvailable ? "YES" : "NO", availableCount));
    }

    private Book chooseBook() throws SQLException {
        List<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) {
            ConsoleUI.showInfo("No books exist in the catalog. Add a book first.");
            return null;
        }
        ConsoleUI.showInfo("Available books in catalog:");
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            System.out.printf("  %d. %s (ISBN: %s, ID: %s)%n", i + 1, b.getTitle(), b.getIsbn(), b.getBookId());
        }
        while (true) {
            int selection = ConsoleInput.getInt("Select book number (0 to cancel): ");
            if (selection == 0) {
                ConsoleUI.showInfo("Operation cancelled.");
                return null;
            }
            if (selection >= 1 && selection <= books.size()) {
                return books.get(selection - 1);
            }
            ConsoleUI.showError("Choose a listed book number.");
        }
    }

    private CopyStatus chooseStatus(CopyStatus defaultStatus) {
        CopyStatus[] statuses = CopyStatus.values();
        ConsoleUI.showInfo("Copy statuses:");
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, statuses[i]);
        }
        while (true) {
            String input = ConsoleInput.getString("Select status number [Enter for " + defaultStatus + "]: ");
            if (input.isBlank()) {
                return defaultStatus;
            }
            try {
                int index = Integer.parseInt(input) - 1;
                if (index >= 0 && index < statuses.length) {
                    return statuses[index];
                }
            } catch (NumberFormatException ignored) {
                // Show validation message below.
            }
            ConsoleUI.showError("Choose a valid status number.");
        }
    }

    private void showCopies(List<BookCopy> copies) {
        if (copies.isEmpty()) {
            ConsoleUI.showInfo("No book copies found.");
            return;
        }
        ConsoleUI.displaySeparator();
        copies.forEach(this::showCopy);
    }

    private void showCopy(BookCopy copy) {
        Book book = copy.getBook();
        System.out.printf("Copy ID: %s | Status: %s%n", copy.getCopyId(), copy.getStatus());
        System.out.printf("Book: %s (ID: %s | ISBN: %s)%n",
                book != null ? book.getTitle() : "(unknown)",
                book != null ? book.getBookId() : "-",
                book != null ? book.getIsbn() : "-");
        ConsoleUI.displaySeparator();
    }
}
