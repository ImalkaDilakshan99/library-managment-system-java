package com.library.repository;

import com.library.model.BookCopy;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookCopyRepository {

    // Add a new book copy
    void addBookCopy(BookCopy bookCopy) throws SQLException;

    // Update an existing book copy
    boolean updateBookCopy(BookCopy bookCopy) throws SQLException;

    // Delete a book copy using its ID
    boolean deleteBookCopy(String copyId) throws SQLException;

    // Find a book copy using its ID
    Optional<BookCopy> findById(String copyId) throws SQLException;

    // Find all copies of a book
    List<BookCopy> findByBookId(String bookId) throws SQLException;

    // Retrieve all book copies
    List<BookCopy> findAll() throws SQLException;

    // Find available copies of a book
    List<BookCopy> findAvailableByBookId(String bookId) throws SQLException;

    // Count available copies of a book
    int countAvailableByBookId(String bookId) throws SQLException;
}
