
package com.library.repository;

import com.library.model.Book;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookRepository {

    // Add a new book
    void addBook(Book book) throws SQLException;

    // Update an existing book
    boolean updateBook(Book book) throws SQLException;

    // Delete a book using its ID
    boolean deleteBook(String bookId) throws SQLException;

    // Find a book using its ID
    Optional<Book> findById(String bookId) throws SQLException;

    // Retrieve all books
    List<Book> findAll() throws SQLException;

    // Search books by title, ISBN, author, or category
    List<Book> searchBooks(String keyword) throws SQLException;
}
