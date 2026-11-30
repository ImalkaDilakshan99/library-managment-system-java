package com.library.repository;

import com.library.model.Book;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Book} entities.
 */
public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(int id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();

    void deleteById(int id);
}
