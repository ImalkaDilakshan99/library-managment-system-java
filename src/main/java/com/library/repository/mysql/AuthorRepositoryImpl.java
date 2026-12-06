package com.library.repository.mysql;

import com.library.model.Author;
import com.library.repository.AuthorRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorRepositoryImpl extends JdbcRepositorySupport
        implements AuthorRepository {

    private static final String SELECT_AUTHORS =
            "SELECT author_id, name, biography FROM authors";

    @Override
    public void addAuthor(Author author) throws SQLException {
        String sql =
                "INSERT INTO authors(author_id, name, biography) VALUES(?, ?, ?)";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, author.getAuthorId());
            statement.setString(2, author.getName());
            statement.setString(3, author.getBiography());
            statement.executeUpdate();
        }
    }

    @Override
    public boolean updateAuthor(Author author) throws SQLException {
        String sql =
                "UPDATE authors SET name = ?, biography = ? WHERE author_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, author.getName());
            statement.setString(2, author.getBiography());
            statement.setString(3, author.getAuthorId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteAuthor(String authorId) throws SQLException {
        String sql = "DELETE FROM authors WHERE author_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, authorId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Author> findById(String authorId) throws SQLException {
        String sql = SELECT_AUTHORS + " WHERE author_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, authorId);
            return readAuthors(statement).stream().findFirst();
        }
    }

    @Override
    public List<Author> findAll() throws SQLException {
        String sql = SELECT_AUTHORS + " ORDER BY name";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            return readAuthors(statement);
        }
    }

    @Override
    public List<Author> searchAuthors(String keyword) throws SQLException {
        String sql = SELECT_AUTHORS
                + " WHERE name LIKE ? OR biography LIKE ? ORDER BY name";
        String searchPattern = "%" + keyword + "%";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            return readAuthors(statement);
        }
    }

    private List<Author> readAuthors(PreparedStatement statement)
            throws SQLException {
        List<Author> authors = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                authors.add(new Author(
                        resultSet.getString("author_id"),
                        resultSet.getString("name"),
                        resultSet.getString("biography")
                ));
            }
        }

        return authors;
    }
}
