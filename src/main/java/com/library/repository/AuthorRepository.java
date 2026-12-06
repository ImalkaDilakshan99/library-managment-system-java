package com.library.repository;

import com.library.model.Author;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface AuthorRepository {

    // Add a new author
    void addAuthor(Author author) throws SQLException;

    // Update an existing author
    boolean updateAuthor(Author author) throws SQLException;

    // Delete an author using its ID
    boolean deleteAuthor(String authorId) throws SQLException;

    // Find an author using its ID
    Optional<Author> findById(String authorId) throws SQLException;

    // Retrieve all authors
    List<Author> findAll() throws SQLException;

    // Search authors by name or biography
    List<Author> searchAuthors(String keyword) throws SQLException;
}
