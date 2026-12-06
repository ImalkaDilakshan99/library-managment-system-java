
package com.library.service;

import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.CopyStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * BookCopyService handles business logic related to physical book copies.
 *
 * Responsibilities:
 * - Add book copies
 * - Update book copies
 * - Delete book copies
 * - Find copies by ID
 * - Find copies by book ID
 * - Check available copies
 * - Validate book copy information
 */
public class BookCopyService {

    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;

    // Constructor injection
    public BookCopyService(
            BookCopyRepository bookCopyRepository,
            BookRepository bookRepository) {

        if (bookCopyRepository == null || bookRepository == null) {
            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
    }

    /**
     * Add a new physical book copy.
     */
    public void addBookCopy(BookCopy bookCopy) throws SQLException {

        validateBookCopy(bookCopy);
        validateBookExists(bookCopy.getBook().getBookId());

        Optional<BookCopy> existingCopy =
                bookCopyRepository.findById(bookCopy.getCopyId());

        if (existingCopy.isPresent()) {
            throw new IllegalArgumentException(
                    "Book copy already exists with ID: "
                            + bookCopy.getCopyId()
            );
        }

        bookCopyRepository.addBookCopy(bookCopy);
    }

    /**
     * Update an existing book copy.
     */
    public boolean updateBookCopy(BookCopy bookCopy)
            throws SQLException {

        validateBookCopy(bookCopy);
        validateBookExists(bookCopy.getBook().getBookId());

        Optional<BookCopy> existingCopy =
                bookCopyRepository.findById(bookCopy.getCopyId());

        if (existingCopy.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book copy not found with ID: "
                            + bookCopy.getCopyId()
            );
        }

        return bookCopyRepository.updateBookCopy(bookCopy);
    }

    /**
     * Delete a book copy.
     */
    public boolean deleteBookCopy(String copyId)
            throws SQLException {

        if (copyId == null || copyId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Copy ID cannot be empty."
            );
        }

        Optional<BookCopy> existingCopy =
                bookCopyRepository.findById(copyId);

        if (existingCopy.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book copy not found with ID: " + copyId
            );
        }

        CopyStatus status = existingCopy.get().getStatus();

        if (status == CopyStatus.BORROWED ||
                status == CopyStatus.RESERVED) {

            throw new IllegalArgumentException(
                    "Cannot delete a borrowed or reserved book copy."
            );
        }

        return bookCopyRepository.deleteBookCopy(copyId);
    }

    /**
     * Find a book copy using its ID.
     */
    public Optional<BookCopy> getBookCopyById(String copyId)
            throws SQLException {

        if (copyId == null || copyId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Copy ID cannot be empty."
            );
        }

        return bookCopyRepository.findById(copyId);
    }

    /**
     * Get all physical copies of a particular book.
     */
    public List<BookCopy> getCopiesByBookId(String bookId)
            throws SQLException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book ID cannot be empty."
            );
        }

        return bookCopyRepository.findByBookId(bookId);
    }

    /**
     * Retrieve all book copies.
     */
    public List<BookCopy> getAllBookCopies() throws SQLException {

        return bookCopyRepository.findAll();
    }

    /**
     * Retrieve available copies of a particular book.
     */
    public List<BookCopy> getAvailableCopies(String bookId)
            throws SQLException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book ID cannot be empty."
            );
        }

        return bookCopyRepository.findAvailableByBookId(bookId);
    }

    /**
     * Count available copies of a particular book.
     */
    public int getAvailableCopyCount(String bookId)
            throws SQLException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book ID cannot be empty."
            );
        }

        return bookCopyRepository.countAvailableByBookId(bookId);
    }

    /**
     * Check whether a book has available copies.
     */
    public boolean hasAvailableCopies(String bookId)
            throws SQLException {

        return getAvailableCopyCount(bookId) > 0;
    }

    /**
     * Validate book copy information.
     */
    private void validateBookCopy(BookCopy bookCopy) {

        if (bookCopy == null) {
            throw new IllegalArgumentException(
                    "Book copy cannot be null."
            );
        }

        if (bookCopy.getCopyId() == null ||
                bookCopy.getCopyId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Copy ID is required."
            );
        }

        if (bookCopy.getBook() == null ||
                bookCopy.getBook().getBookId() == null ||
                bookCopy.getBook().getBookId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "A valid book reference is required."
            );
        }

        if (bookCopy.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Book copy status is required."
            );
        }
    }

    /**
     * Check whether the referenced book exists.
     */
    private void validateBookExists(String bookId)
            throws SQLException {

        Optional<Book> book = bookRepository.findById(bookId);

        if (book.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book not found with ID: " + bookId
            );
        }
    }
}
