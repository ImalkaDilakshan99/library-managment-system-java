package com.library.presentation.member;

import com.library.model.Author;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.BookCopyService;
import com.library.service.BookService;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/** Console presentation for read-only member book browsing and searching. */
public class MemberBookMenu {

    private final BookService bookService;
    private final BookCopyService bookCopyService;

    public MemberBookMenu(BookService bookService, BookCopyService bookCopyService) {
        if (bookService == null || bookCopyService == null) {
            throw new IllegalArgumentException("BookService and BookCopyService are required.");
        }
        this.bookService = bookService;
        this.bookCopyService = bookCopyService;
    }

    public void displaySearchMenu() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("SEARCH BOOKS");
            ConsoleUI.displayMenuOption("1.", "Search by Title");
            ConsoleUI.displayMenuOption("2.", "Search by Author");
            ConsoleUI.displayMenuOption("3.", "Search by Category");
            ConsoleUI.displayMenuOption("4.", "Search by ISBN");
            ConsoleUI.displayMenuOption("5.", "View Detailed Book Information");
            ConsoleUI.displayMenuOption("6.", "View All Available Books");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::searchByTitle);
                case 2 -> ConsoleUI.runSafely(this::searchByAuthor);
                case 3 -> ConsoleUI.runSafely(this::searchByCategory);
                case 4 -> ConsoleUI.runSafely(this::searchByIsbn);
                case 5 -> ConsoleUI.runSafely(this::viewDetailedBookInfo);
                case 6 -> ConsoleUI.runSafely(this::viewAvailableBooks);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    public void viewAvailableBooks() {
        ConsoleUI.runSafely(() -> {
            List<Book> allBooks = bookService.getAllBooks();
            List<Book> availableBooks = new java.util.ArrayList<>();
            for (Book book : allBooks) {
                if (bookCopyService.hasAvailableCopies(book.getBookId())) {
                    availableBooks.add(book);
                }
            }
            showBooks(availableBooks);
        });
    }

    private void searchByTitle() throws SQLException {
        String title = ConsoleInput.getRequiredString("Enter book title keyword: ");
        String lower = title.toLowerCase(Locale.ROOT);
        List<Book> matches = bookService.searchBooks(title).stream()
                .filter(b -> b.getTitle() != null && b.getTitle().toLowerCase(Locale.ROOT).contains(lower))
                .toList();
        showBooks(matches);
    }

    private void searchByAuthor() throws SQLException {
        String authorName = ConsoleInput.getRequiredString("Enter author name keyword: ");
        String lower = authorName.toLowerCase(Locale.ROOT);
        List<Book> matches = bookService.searchBooks(authorName).stream()
                .filter(b -> b.getAuthors().stream()
                        .anyMatch(a -> a.getName() != null && a.getName().toLowerCase(Locale.ROOT).contains(lower)))
                .toList();
        showBooks(matches);
    }

    private void searchByCategory() throws SQLException {
        String categoryName = ConsoleInput.getRequiredString("Enter category name keyword: ");
        String lower = categoryName.toLowerCase(Locale.ROOT);
        List<Book> matches = bookService.searchBooks(categoryName).stream()
                .filter(b -> b.getCategory() != null
                        && b.getCategory().getName() != null
                        && b.getCategory().getName().toLowerCase(Locale.ROOT).contains(lower))
                .toList();
        showBooks(matches);
    }

    private void searchByIsbn() throws SQLException {
        String isbn = ConsoleInput.getRequiredString("Enter ISBN: ");
        String normalizedInput = normalizeIsbn(isbn);
        List<Book> matches = bookService.searchBooks(isbn).stream()
                .filter(b -> normalizeIsbn(b.getIsbn()).contains(normalizedInput))
                .toList();
        showBooks(matches);
    }

    private void viewDetailedBookInfo() throws SQLException {
        String bookId = ConsoleInput.getRequiredString("Enter Book ID: ");
        Optional<Book> result = bookService.getBookById(bookId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + bookId + ".");
            return;
        }
        Book book = result.get();
        List<BookCopy> copies = bookCopyService.getCopiesByBookId(bookId);
        int availableCount = bookCopyService.getAvailableCopyCount(bookId);

        ConsoleUI.displaySeparator();
        showBook(book);
        System.out.printf("Total Copies: %d | Available Copies: %d%n", copies.size(), availableCount);
        if (!copies.isEmpty()) {
            System.out.println("Physical Copies:");
            for (BookCopy copy : copies) {
                System.out.printf("  - Copy ID: %s | Status: %s%n", copy.getCopyId(), copy.getStatus());
            }
        }
        ConsoleUI.displaySeparator();
    }

    private void showBooks(List<Book> books) throws SQLException {
        if (books.isEmpty()) {
            ConsoleUI.showInfo("No matching books found.");
            return;
        }
        ConsoleUI.displaySeparator();
        for (Book book : books) {
            showBook(book);
            int available = bookCopyService.getAvailableCopyCount(book.getBookId());
            System.out.printf("Available Copies: %d%n", available);
            ConsoleUI.displaySeparator();
        }
    }

    private void showBook(Book book) {
        String authors = book.getAuthors().stream()
                .map(Author::getName)
                .collect(Collectors.joining(", "));
        String categoryName = book.getCategory() != null ? book.getCategory().getName() : "(none)";

        System.out.printf("Book ID: %s | ISBN: %s%n", book.getBookId(), book.getIsbn());
        System.out.printf("Title: %s%n", book.getTitle());
        System.out.printf("Author(s): %s | Category: %s%n",
                authors.isBlank() ? "(none)" : authors, categoryName);
        System.out.printf("Publisher: %s | Publication Year: %d%n",
                book.getPublisher(), book.getPublicationYear());
    }

    private String normalizeIsbn(String isbn) {
        return isbn == null ? "" : isbn.replace("-", "").replace(" ", "").trim().toUpperCase(Locale.ROOT);
    }
}
