package com.library.presentation.librarian;

import com.library.model.Category;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.CategoryService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian category management operations. */
public class CategoryManagementMenu {

    private final CategoryService categoryService;

    public CategoryManagementMenu(CategoryService categoryService) {
        if (categoryService == null) {
            throw new IllegalArgumentException("CategoryService cannot be null.");
        }
        this.categoryService = categoryService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("CATEGORY MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Add Category");
            ConsoleUI.displayMenuOption("2.", "View All Categories");
            ConsoleUI.displayMenuOption("3.", "Search Category");
            ConsoleUI.displayMenuOption("4.", "View Category by ID");
            ConsoleUI.displayMenuOption("5.", "Update Category");
            ConsoleUI.displayMenuOption("6.", "Delete Category");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::addCategory);
                case 2 -> ConsoleUI.runSafely(() -> showCategories(categoryService.getAllCategories()));
                case 3 -> ConsoleUI.runSafely(this::searchCategories);
                case 4 -> ConsoleUI.runSafely(this::viewCategoryById);
                case 5 -> ConsoleUI.runSafely(this::updateCategory);
                case 6 -> ConsoleUI.runSafely(this::deleteCategory);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void addCategory() throws SQLException {
        String name = ConsoleInput.getRequiredString("Category Name: ");
        String description = ConsoleInput.getString("Description (optional): ");
        String id = "CAT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        Category category = new Category(id, name, description);
        categoryService.addCategory(category);
        ConsoleUI.showSuccess("Category added with ID " + id + ".");
    }

    private void searchCategories() throws SQLException {
        String keyword = ConsoleInput.getRequiredString("Search category name or description: ");
        showCategories(categoryService.searchCategories(keyword));
    }

    private void viewCategoryById() throws SQLException {
        String id = ConsoleInput.getRequiredString("Category ID: ");
        Optional<Category> result = categoryService.getCategoryById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No category found with ID " + id + ".");
        } else {
            ConsoleUI.displaySeparator();
            showCategory(result.get());
        }
    }

    private void updateCategory() throws SQLException {
        String id = ConsoleInput.getRequiredString("Category ID to update: ");
        Optional<Category> result = categoryService.getCategoryById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No category found with ID " + id + ".");
            return;
        }

        Category category = result.get();
        ConsoleUI.displaySeparator();
        showCategory(category);
        ConsoleUI.showInfo("Press Enter to keep an existing value.");

        String nameInput = ConsoleInput.getString("Name [" + category.getName() + "]: ");
        String currentDesc = category.getDescription() == null ? "" : category.getDescription();
        String descInput = ConsoleInput.getString("Description [" + currentDesc + "]: ");

        if (!nameInput.isBlank()) {
            category.setName(nameInput);
        }
        if (!descInput.isBlank()) {
            category.setDescription(descInput);
        }

        if (categoryService.updateCategory(category)) {
            ConsoleUI.showSuccess("Category updated.");
        } else {
            ConsoleUI.showError("Category could not be updated.");
        }
    }

    private void deleteCategory() throws SQLException {
        String id = ConsoleInput.getRequiredString("Category ID to delete: ");
        Optional<Category> result = categoryService.getCategoryById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No category found with ID " + id + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showCategory(result.get());
        if (!ConsoleInput.confirm("Delete this category?")) {
            ConsoleUI.showInfo("Deletion cancelled.");
            return;
        }

        try {
            if (categoryService.deleteCategory(id)) {
                ConsoleUI.showSuccess("Category deleted.");
            } else {
                ConsoleUI.showError("Category could not be deleted.");
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                ConsoleUI.showError("This category cannot be deleted while books are assigned to it.");
            } else {
                throw e;
            }
        }
    }

    private void showCategories(List<Category> categories) {
        if (categories.isEmpty()) {
            ConsoleUI.showInfo("No categories found.");
            return;
        }
        ConsoleUI.displaySeparator();
        categories.forEach(this::showCategory);
    }

    private void showCategory(Category category) {
        String desc = (category.getDescription() == null || category.getDescription().isBlank())
                ? "(none)" : category.getDescription();
        System.out.printf("ID: %s | Name: %s%n", category.getCategoryId(), category.getName());
        System.out.printf("Description: %s%n", desc);
        ConsoleUI.displaySeparator();
    }
}
