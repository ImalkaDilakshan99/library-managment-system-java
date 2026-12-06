package com.library.repository;

import com.library.model.Category;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    // Add a new category
    void addCategory(Category category) throws SQLException;

    // Update an existing category
    boolean updateCategory(Category category) throws SQLException;

    // Delete a category using its ID
    boolean deleteCategory(String categoryId) throws SQLException;

    // Find a category using its ID
    Optional<Category> findById(String categoryId) throws SQLException;

    // Retrieve all categories
    List<Category> findAll() throws SQLException;

    // Search categories by name or description
    List<Category> searchCategories(String keyword) throws SQLException;
}
