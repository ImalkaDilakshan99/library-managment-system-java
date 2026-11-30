package com.library.service;

import com.library.model.Book;
import com.library.repository.BookRepository;
import java.util.List;
import java.util.Optional;

/**
 * Provides catalog operations for managing and searching books.
 */
public class CatalogService {

    private final BookRepository bookRepository;

    public CatalogService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book addBook(Book book) {
        return bookRepository.save(book);
    }

    public Optional<Book> findById(int id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public void removeBook(int id) {
        bookRepository.deleteById(id);
    }
}
