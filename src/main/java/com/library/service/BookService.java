
package com.library.service;

import com.library.model.Book;
import com.library.repository.BookRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * BookService handles business logic related to books.
 *
 * Responsibilities:
 * - Add books
 * - Update books
 * - Delete books
 * - Find books
 * - Search books
 * - Validate book information
 */
public class BookService {

    private final BookRepository bookRepository;

    // Constructor injection (Dependency Inversion Principle)
    public BookService(BookRepository bookRepository) {
        if (bookRepository == null) {
            throw new IllegalArgumentException(
                    "BookRepository cannot be null."
            );
        }

        this.bookRepository = bookRepository;
    }

    /**
     * Add a new book.
     */
    public void addBook(Book book) throws SQLException {

        validateBook(book);

        // Check duplicate ISBN
        boolean isbnExists = bookRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        normalizeIsbn(existing.getIsbn())
                                .equals(normalizeIsbn(book.getIsbn()))
                );

        if (isbnExists) {
            throw new IllegalArgumentException(
                    "A book with this ISBN already exists."
            );
        }

        bookRepository.addBook(book);
    }

    /**
     * Update an existing book.
     */
    public boolean updateBook(Book book) throws SQLException {

        validateBook(book);

        // Check whether the book exists
        Optional<Book> existingBook =
                bookRepository.findById(book.getBookId());

        if (existingBook.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book not found with ID: " + book.getBookId()
            );
        }

        // Prevent duplicate ISBN belonging to another book
        boolean duplicateIsbn = bookRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        !existing.getBookId().equals(book.getBookId())
                        && normalizeIsbn(existing.getIsbn())
                                .equals(normalizeIsbn(book.getIsbn()))
                );

        if (duplicateIsbn) {
            throw new IllegalArgumentException(
                    "Another book already uses this ISBN."
            );
        }

        return bookRepository.updateBook(book);
    }

    /**
     * Delete a book using its ID.
     */
    public boolean deleteBook(String bookId) throws SQLException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book ID cannot be empty."
            );
        }

        Optional<Book> book = bookRepository.findById(bookId);

        if (book.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book not found with ID: " + bookId
            );
        }

        return bookRepository.deleteBook(bookId);
    }

    /**
     * Find a book using its ID.
     */
    public Optional<Book> getBookById(String bookId)
            throws SQLException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book ID cannot be empty."
            );
        }

        return bookRepository.findById(bookId);
    }

    /**
     * Get all books.
     */
    public List<Book> getAllBooks() throws SQLException {

        return bookRepository.findAll();
    }

    /**
     * Search books by keyword.
     */
    public List<Book> searchBooks(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return bookRepository.findAll();
        }

        return bookRepository.searchBooks(keyword.trim());
    }

    /**
     * Validate book information.
     */
    private void validateBook(Book book) {

        if (book == null) {
            throw new IllegalArgumentException(
                    "Book cannot be null."
            );
        }

        if (book.getBookId() == null ||
                book.getBookId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Book ID is required."
            );
        }

        if (book.getIsbn() == null ||
                book.getIsbn().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "ISBN is required."
            );
        }

        if (book.getTitle() == null ||
                book.getTitle().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Book title is required."
            );
        }

        if (book.getCategory() == null) {
            throw new IllegalArgumentException(
                    "Book category is required."
            );
        }

        if (book.getAuthors() == null ||
                book.getAuthors().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one author is required."
            );
        }

        if (book.getPublicationYear() < 0) {
            throw new IllegalArgumentException(
                    "Publication year cannot be negative."
            );
        }
    }

    /**
     * Normalize ISBN for duplicate checking.
     */
    private String normalizeIsbn(String isbn) {

        if (isbn == null) {
            return "";
        }

        return isbn.replace("-", "")
                   .replace(" ", "")
                   .trim()
                   .toUpperCase();
    }
}
