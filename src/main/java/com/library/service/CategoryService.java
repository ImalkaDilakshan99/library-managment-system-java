
package com.library.service;

import com.library.model.Category;
import com.library.repository.CategoryRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * CategoryService handles business logic related to book categories.
 *
 * Responsibilities:
 * - Add categories
 * - Update categories
 * - Delete categories
 * - Find categories
 * - Retrieve all categories
 * - Search categories
 * - Validate category information
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Constructor injection (Dependency Inversion Principle)
    public CategoryService(CategoryRepository categoryRepository) {

        if (categoryRepository == null) {
            throw new IllegalArgumentException(
                    "CategoryRepository cannot be null."
            );
        }

        this.categoryRepository = categoryRepository;
    }

    /**
     * Add a new category.
     */
    public void addCategory(Category category) throws SQLException {

        validateCategory(category);

        // Check whether category ID already exists
        Optional<Category> existingCategory =
                categoryRepository.findById(category.getCategoryId());

        if (existingCategory.isPresent()) {
            throw new IllegalArgumentException(
                    "Category already exists with ID: "
                            + category.getCategoryId()
            );
        }

        categoryRepository.addCategory(category);
    }

    /**
     * Update an existing category.
     */
    public boolean updateCategory(Category category)
            throws SQLException {

        validateCategory(category);

        Optional<Category> existingCategory =
                categoryRepository.findById(category.getCategoryId());

        if (existingCategory.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category not found with ID: "
                            + category.getCategoryId()
            );
        }

        return categoryRepository.updateCategory(category);
    }

    /**
     * Delete a category using its ID.
     */
    public boolean deleteCategory(String categoryId)
            throws SQLException {

        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category ID cannot be empty."
            );
        }

        Optional<Category> category =
                categoryRepository.findById(categoryId);

        if (category.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category not found with ID: " + categoryId
            );
        }

        return categoryRepository.deleteCategory(categoryId);
    }

    /**
     * Find a category using its ID.
     */
    public Optional<Category> getCategoryById(String categoryId)
            throws SQLException {

        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category ID cannot be empty."
            );
        }

        return categoryRepository.findById(categoryId);
    }

    /**
     * Retrieve all categories.
     */
    public List<Category> getAllCategories() throws SQLException {

        return categoryRepository.findAll();
    }

    /**
     * Search categories by keyword.
     */
    public List<Category> searchCategories(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return categoryRepository.findAll();
        }

        return categoryRepository.searchCategories(keyword.trim());
    }

    /**
     * Validate category information.
     */
    private void validateCategory(Category category) {

        if (category == null) {
            throw new IllegalArgumentException(
                    "Category cannot be null."
            );
        }

        if (category.getCategoryId() == null ||
                category.getCategoryId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category ID is required."
            );
        }

        if (category.getName() == null ||
                category.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category name is required."
            );
        }
    }
}
