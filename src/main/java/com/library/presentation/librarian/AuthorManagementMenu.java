package com.library.presentation.librarian;

import com.library.model.Author;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.AuthorService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian author management operations. */
public class AuthorManagementMenu {

    private final AuthorService authorService;

    public AuthorManagementMenu(AuthorService authorService) {
        if (authorService == null) {
            throw new IllegalArgumentException("AuthorService cannot be null.");
        }
        this.authorService = authorService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("AUTHOR MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Add Author");
            ConsoleUI.displayMenuOption("2.", "View All Authors");
            ConsoleUI.displayMenuOption("3.", "Search Author");
            ConsoleUI.displayMenuOption("4.", "View Author by ID");
            ConsoleUI.displayMenuOption("5.", "Update Author");
            ConsoleUI.displayMenuOption("6.", "Delete Author");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::addAuthor);
                case 2 -> ConsoleUI.runSafely(() -> showAuthors(authorService.getAllAuthors()));
                case 3 -> ConsoleUI.runSafely(this::searchAuthors);
                case 4 -> ConsoleUI.runSafely(this::viewAuthorById);
                case 5 -> ConsoleUI.runSafely(this::updateAuthor);
                case 6 -> ConsoleUI.runSafely(this::deleteAuthor);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void addAuthor() throws SQLException {
        String name = ConsoleInput.getRequiredString("Author Name: ");
        String biography = ConsoleInput.getString("Biography (optional): ");
        String id = "AUTH-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        Author author = new Author(id, name, biography);
        authorService.addAuthor(author);
        ConsoleUI.showSuccess("Author added with ID " + id + ".");
    }

    private void searchAuthors() throws SQLException {
        String keyword = ConsoleInput.getRequiredString("Search author name or biography: ");
        showAuthors(authorService.searchAuthors(keyword));
    }

    private void viewAuthorById() throws SQLException {
        String id = ConsoleInput.getRequiredString("Author ID: ");
        Optional<Author> result = authorService.getAuthorById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No author found with ID " + id + ".");
        } else {
            ConsoleUI.displaySeparator();
            showAuthor(result.get());
        }
    }

    private void updateAuthor() throws SQLException {
        String id = ConsoleInput.getRequiredString("Author ID to update: ");
        Optional<Author> result = authorService.getAuthorById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No author found with ID " + id + ".");
            return;
        }

        Author author = result.get();
        ConsoleUI.displaySeparator();
        showAuthor(author);
        ConsoleUI.showInfo("Press Enter to keep an existing value.");

        String nameInput = ConsoleInput.getString("Name [" + author.getName() + "]: ");
        String currentBio = author.getBiography() == null ? "" : author.getBiography();
        String bioInput = ConsoleInput.getString("Biography [" + currentBio + "]: ");

        if (!nameInput.isBlank()) {
            author.setName(nameInput);
        }
        if (!bioInput.isBlank()) {
            author.setBiography(bioInput);
        }

        if (authorService.updateAuthor(author)) {
            ConsoleUI.showSuccess("Author updated.");
        } else {
            ConsoleUI.showError("Author could not be updated.");
        }
    }

    private void deleteAuthor() throws SQLException {
        String id = ConsoleInput.getRequiredString("Author ID to delete: ");
        Optional<Author> result = authorService.getAuthorById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No author found with ID " + id + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showAuthor(result.get());
        if (!ConsoleInput.confirm("Delete this author?")) {
            ConsoleUI.showInfo("Deletion cancelled.");
            return;
        }

        try {
            if (authorService.deleteAuthor(id)) {
                ConsoleUI.showSuccess("Author deleted.");
            } else {
                ConsoleUI.showError("Author could not be deleted.");
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                ConsoleUI.showError("This author cannot be deleted because books are currently linked to them.");
            } else {
                throw e;
            }
        }
    }

    private void showAuthors(List<Author> authors) {
        if (authors.isEmpty()) {
            ConsoleUI.showInfo("No authors found.");
            return;
        }
        ConsoleUI.displaySeparator();
        authors.forEach(this::showAuthor);
    }

    private void showAuthor(Author author) {
        String bio = (author.getBiography() == null || author.getBiography().isBlank())
                ? "(none)" : author.getBiography();
        System.out.printf("ID: %s | Name: %s%n", author.getAuthorId(), author.getName());
        System.out.printf("Biography: %s%n", bio);
        ConsoleUI.displaySeparator();
    }
}
