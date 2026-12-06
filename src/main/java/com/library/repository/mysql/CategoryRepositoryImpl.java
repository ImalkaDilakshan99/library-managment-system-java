package com.library.repository.mysql;

import com.library.model.Category;
import com.library.repository.CategoryRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryRepositoryImpl extends JdbcRepositorySupport
        implements CategoryRepository {

    private static final String SELECT_CATEGORIES =
            "SELECT category_id, name, description FROM categories";

    @Override
    public void addCategory(Category category) throws SQLException {
        String sql =
                "INSERT INTO categories(category_id, name, description) VALUES(?, ?, ?)";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getCategoryId());
            statement.setString(2, category.getName());
            statement.setString(3, category.getDescription());
            statement.executeUpdate();
        }
    }

    @Override
    public boolean updateCategory(Category category) throws SQLException {
        String sql =
                "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.setString(3, category.getCategoryId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteCategory(String categoryId) throws SQLException {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, categoryId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Category> findById(String categoryId) throws SQLException {
        String sql = SELECT_CATEGORIES + " WHERE category_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, categoryId);
            return readCategories(statement).stream().findFirst();
        }
    }

    @Override
    public List<Category> findAll() throws SQLException {
        String sql = SELECT_CATEGORIES + " ORDER BY name";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            return readCategories(statement);
        }
    }

    @Override
    public List<Category> searchCategories(String keyword) throws SQLException {
        String sql = SELECT_CATEGORIES
                + " WHERE name LIKE ? OR description LIKE ? ORDER BY name";
        String searchPattern = "%" + keyword + "%";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            return readCategories(statement);
        }
    }

    private List<Category> readCategories(PreparedStatement statement)
            throws SQLException {
        List<Category> categories = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(new Category(
                        resultSet.getString("category_id"),
                        resultSet.getString("name"),
                        resultSet.getString("description")
                ));
            }
        }

        return categories;
    }
}
