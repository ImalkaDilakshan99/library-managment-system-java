package com.library.presentation.librarian;

import com.library.model.Author;
import com.library.model.Book;
import com.library.model.Category;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.AuthorService;
import com.library.service.BookService;
import com.library.service.CategoryService;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Console presentation for librarian book operations. */
public class BookManagementMenu {
    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;

    public BookManagementMenu(BookService bookService, AuthorService authorService,
            CategoryService categoryService) {
        if (bookService == null || authorService == null || categoryService == null) {
            throw new IllegalArgumentException("Book, author, and category services are required.");
        }
        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("BOOK MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Add Book");
            ConsoleUI.displayMenuOption("2.", "View All Books");
            ConsoleUI.displayMenuOption("3.", "Search Books (title, author, category, ISBN)");
            ConsoleUI.displayMenuOption("4.", "View Book by ID");
            ConsoleUI.displayMenuOption("5.", "Update Book");
            ConsoleUI.displayMenuOption("6.", "Delete Book");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> runSafely(this::addBook);
                case 2 -> runSafely(() -> showBooks(bookService.getAllBooks()));
                case 3 -> runSafely(this::searchBooks);
                case 4 -> runSafely(this::viewBookById);
                case 5 -> runSafely(this::updateBook);
                case 6 -> runSafely(this::deleteBook);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running)
                ConsoleInput.pause();
        }
    }

    private void addBook() throws SQLException {
        String isbn = required("ISBN: ");
        String title = required("Title: ");
        List<Author> authors = chooseAuthors(null);
        Category category = chooseCategory(null);
        String publisher = required("Publisher: ");
        int year = readYear(null);

        String id = "BOOK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        Book book = new Book(id, isbn, title, authors, category, publisher, year);
        bookService.addBook(book);
        ConsoleUI.showSuccess("Book added with ID " + id + ".");
    }

    private void searchBooks() throws SQLException {
        String keyword = ConsoleInput.getString("Search title, author, category, or ISBN: ");
        if (keyword.isBlank()) {
            ConsoleUI.showError("Enter a search term.");
            return;
        }
        showBooks(bookService.searchBooks(keyword));
    }

    private void viewBookById() throws SQLException {
        String id = required("Book ID: ");
        Optional<Book> result = bookService.getBookById(id);
        if (result.isEmpty())
            ConsoleUI.showInfo("No book found with ID " + id + ".");
        else
            showBook(result.get());
    }

    private void updateBook() throws SQLException {
        String id = required("Book ID to update: ");
        Optional<Book> result = bookService.getBookById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + id + ".");
            return;
        }

        Book old = result.get();
        showBook(old);
        ConsoleUI.showInfo("Press Enter to keep an existing value.");
        String titleInput = ConsoleInput.getString("Title [" + old.getTitle() + "]: ");
        List<Author> authors = chooseAuthors(old.getAuthors());
        Category category = chooseCategory(old.getCategory());
        String publisherInput = ConsoleInput.getString("Publisher [" + old.getPublisher() + "]: ");
        int year = readYear(old.getPublicationYear());

        if (!titleInput.isBlank())
            old.setTitle(titleInput);
        old.setAuthors(authors);
        old.setCategory(category);
        if (!publisherInput.isBlank())
            old.setPublisher(publisherInput);
        old.setPublicationYear(year);

        if (bookService.updateBook(old))
            ConsoleUI.showSuccess("Book updated.");
        else
            ConsoleUI.showError("The book could not be updated.");
    }

    private void deleteBook() throws SQLException {
        String id = required("Book ID to delete: ");
        Optional<Book> result = bookService.getBookById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + id + ".");
            return;
        }
        showBook(result.get());
        String confirmation = ConsoleInput.getString("Delete this book? (y/N): ");
        if (!confirmation.equalsIgnoreCase("y")) {
            ConsoleUI.showInfo("Deletion cancelled.");
            return;
        }
        try {
            if (bookService.deleteBook(id))
                ConsoleUI.showSuccess("Book deleted.");
            else
                ConsoleUI.showError("The book could not be deleted.");
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                ConsoleUI.showError("This book cannot be deleted while copies, loans, or reservations refer to it.");
            } else {
                throw e;
            }
        }
    }

    /**
     * Blank input keeps current authors during update; comma-separated indexes
     * allow multiple selections.
     */
    private List<Author> chooseAuthors(List<Author> current) throws SQLException {
        List<Author> available = authorService.getAllAuthors();
        if (available.isEmpty())
            throw new IllegalArgumentException("No authors are available. Add an author first.");
        ConsoleUI.showInfo("Available authors:");
        for (int i = 0; i < available.size(); i++) {
            System.out.printf("  %d. %s (ID: %s)%n", i + 1, available.get(i).getName(), available.get(i).getAuthorId());
        }
        while (true) {
            String prompt = current == null ? "Author number(s), comma-separated: "
                    : "Author number(s) [Enter to keep current]: ";
            String input = ConsoleInput.getString(prompt);
            if (input.isBlank() && current != null)
                return new ArrayList<>(current);
            if (input.isBlank()) {
                ConsoleUI.showError("Select at least one author.");
                continue;
            }
            try {
                List<Author> selected = new ArrayList<>();
                for (String part : input.split(",")) {
                    int index = Integer.parseInt(part.trim()) - 1;
                    if (index < 0 || index >= available.size())
                        throw new NumberFormatException();
                    Author author = available.get(index);
                    if (selected.stream().noneMatch(a -> a.getAuthorId().equals(author.getAuthorId())))
                        selected.add(author);
                }
                if (!selected.isEmpty())
                    return selected;
            } catch (NumberFormatException e) {
                ConsoleUI.showError("Enter valid author numbers separated by commas.");
            }
        }
    }

    private Category chooseCategory(Category current) throws SQLException {
        List<Category> available = categoryService.getAllCategories();
        if (available.isEmpty())
            throw new IllegalArgumentException("No categories are available. Add a category first.");
        ConsoleUI.showInfo("Available categories:");
        for (int i = 0; i < available.size(); i++) {
            System.out.printf("  %d. %s (ID: %s)%n", i + 1, available.get(i).getName(),
                    available.get(i).getCategoryId());
        }
        while (true) {
            String prompt = current == null ? "Category number: "
                    : "Category number [Enter to keep " + current.getName() + "]: ";
            String input = ConsoleInput.getString(prompt);
            if (input.isBlank() && current != null)
                return current;
            try {
                int index = Integer.parseInt(input) - 1;
                if (index >= 0 && index < available.size())
                    return available.get(index);
            } catch (NumberFormatException ignored) {
                // Show the same validation message for blank and nonnumeric input.
            }
            ConsoleUI.showError("Choose a listed category number.");
        }
    }

    private int readYear(Integer current) {
        while (true) {
            String prompt = current == null ? "Publication year: " : "Publication year [" + current + "]: ";
            String input = ConsoleInput.getString(prompt);
            if (input.isBlank() && current != null)
                return current;
            try {
                int year = Integer.parseInt(input);
                if (year >= 1 && year <= Year.now().getValue())
                    return year;
            } catch (NumberFormatException ignored) {
                // Report a single friendly validation message below.
            }
            ConsoleUI.showError("Enter a year from 1 to " + Year.now().getValue() + ".");
        }
    }

    private String required(String prompt) {
        while (true) {
            String value = ConsoleInput.getString(prompt);
            if (!value.isBlank())
                return value;
            ConsoleUI.showError("This field cannot be empty.");
        }
    }

    private void showBooks(List<Book> books) {
        if (books.isEmpty()) {
            ConsoleUI.showInfo("No books found.");
            return;
        }
        ConsoleUI.displaySeparator();
        books.forEach(this::showBook);
    }

    private void showBook(Book book) {
        String authors = book.getAuthors().stream().map(Author::getName).collect(Collectors.joining(", "));
        System.out.printf("ID: %s | ISBN: %s | Title: %s%n", book.getBookId(), book.getIsbn(), book.getTitle());
        System.out.printf("Authors: %s | Category: %s%n", authors.isBlank() ? "(none)" : authors,
                book.getCategory() == null ? "(none)" : book.getCategory().getName());
        System.out.printf("Publisher: %s | Year: %d%n", book.getPublisher(), book.getPublicationYear());
        ConsoleUI.displaySeparator();
    }

    private void runSafely(SqlOperation operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException e) {
            ConsoleUI.showError(e.getMessage());
        } catch (SQLException e) {
            ConsoleUI.showError("A database error occurred. Please check the database connection and try again.");
        }
    }

    @FunctionalInterface
    private interface SqlOperation {
        void run() throws SQLException;
    }
}
