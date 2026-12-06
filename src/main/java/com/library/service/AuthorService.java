
package com.library.service;

import com.library.model.Author;
import com.library.repository.AuthorRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * AuthorService handles business logic related to authors.
 *
 * Responsibilities:
 * - Add authors
 * - Update authors
 * - Delete authors
 * - Find authors
 * - Retrieve all authors
 * - Search authors
 * - Validate author information
 */
public class AuthorService {

    private final AuthorRepository authorRepository;

    // Constructor injection
    public AuthorService(AuthorRepository authorRepository) {

        if (authorRepository == null) {
            throw new IllegalArgumentException(
                    "AuthorRepository cannot be null."
            );
        }

        this.authorRepository = authorRepository;
    }

    /**
     * Add a new author.
     */
    public void addAuthor(Author author) throws SQLException {

        validateAuthor(author);

        // Check whether the author ID already exists
        Optional<Author> existingAuthor =
                authorRepository.findById(author.getAuthorId());

        if (existingAuthor.isPresent()) {
            throw new IllegalArgumentException(
                    "Author already exists with ID: "
                            + author.getAuthorId()
            );
        }

        authorRepository.addAuthor(author);
    }

    /**
     * Update an existing author.
     */
    public boolean updateAuthor(Author author) throws SQLException {

        validateAuthor(author);

        Optional<Author> existingAuthor =
                authorRepository.findById(author.getAuthorId());

        if (existingAuthor.isEmpty()) {
            throw new IllegalArgumentException(
                    "Author not found with ID: "
                            + author.getAuthorId()
            );
        }

        return authorRepository.updateAuthor(author);
    }

    /**
     * Delete an author using ID.
     */
    public boolean deleteAuthor(String authorId) throws SQLException {

        if (authorId == null || authorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Author ID cannot be empty."
            );
        }

        Optional<Author> author =
                authorRepository.findById(authorId);

        if (author.isEmpty()) {
            throw new IllegalArgumentException(
                    "Author not found with ID: " + authorId
            );
        }

        return authorRepository.deleteAuthor(authorId);
    }

    /**
     * Find an author using ID.
     */
    public Optional<Author> getAuthorById(String authorId)
            throws SQLException {

        if (authorId == null || authorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Author ID cannot be empty."
            );
        }

        return authorRepository.findById(authorId);
    }

    /**
     * Retrieve all authors.
     */
    public List<Author> getAllAuthors() throws SQLException {

        return authorRepository.findAll();
    }

    /**
     * Search authors by keyword.
     */
    public List<Author> searchAuthors(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return authorRepository.findAll();
        }

        return authorRepository.searchAuthors(keyword.trim());
    }

    /**
     * Validate author information.
     */
    private void validateAuthor(Author author) {

        if (author == null) {
            throw new IllegalArgumentException(
                    "Author cannot be null."
            );
        }

        if (author.getAuthorId() == null ||
                author.getAuthorId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Author ID is required."
            );
        }

        if (author.getName() == null ||
                author.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Author name is required."
            );
        }
    }
}
