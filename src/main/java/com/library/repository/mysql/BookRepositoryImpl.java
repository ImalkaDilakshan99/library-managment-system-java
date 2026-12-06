package com.library.repository.mysql;

import com.library.model.*;
import com.library.repository.BookRepository;
import java.sql.*;
import java.util.*;

/** MySQL implementation; authors are stored in the book_authors link table. */
public class BookRepositoryImpl extends JdbcRepositorySupport implements BookRepository {
    private static final String SELECT = "SELECT b.*,c.name category_name,c.description category_description FROM books b JOIN categories c ON c.category_id=b.category_id";

    @Override
    public void addBook(Book b) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO books(book_id,isbn,title,category_id,publisher,publication_year) VALUES(?,?,?,?,?,?)")) {
                bindBook(p, b);
                p.executeUpdate();
            }
            writeAuthors(c, b);
            c.commit();
        } catch (SQLException e) {
            throw e;
        }
    }

    @Override
    public boolean updateBook(Book b) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "UPDATE books SET isbn=?,title=?,category_id=?,publisher=?,publication_year=? WHERE book_id=?")) {
                p.setString(1, b.getIsbn());
                p.setString(2, b.getTitle());
                p.setString(3, b.getCategory().getCategoryId());
                p.setString(4, b.getPublisher());
                p.setInt(5, b.getPublicationYear());
                p.setString(6, b.getBookId());
                if (p.executeUpdate() == 0) {
                    c.rollback();
                    return false;
                }
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM book_authors WHERE book_id=?")) {
                p.setString(1, b.getBookId());
                p.executeUpdate();
            }
            writeAuthors(c, b);
            c.commit();
            return true;
        }
    }

    @Override
    public boolean deleteBook(String id) throws SQLException {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM books WHERE book_id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Book> findById(String id) throws SQLException {
        return query(SELECT + " WHERE b.book_id=?", id).stream().findFirst();
    }

    @Override
    public List<Book> findAll() throws SQLException {
        return query(SELECT + " ORDER BY b.title", null);
    }

    @Override
    public List<Book> searchBooks(String key) throws SQLException {
        String q = "SELECT DISTINCT b.*,c.name category_name,c.description category_description FROM books b JOIN categories c ON c.category_id=b.category_id LEFT JOIN book_authors ba ON ba.book_id=b.book_id LEFT JOIN authors a ON a.author_id=ba.author_id WHERE b.title LIKE ? OR b.isbn LIKE ? OR a.name LIKE ? OR c.name LIKE ? ORDER BY b.title";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            String k = "%" + key + "%";
            for (int i = 1; i <= 4; i++)
                p.setString(i, k);
            return readBooks(c, p);
        }
    }

    private List<Book> query(String sql, String id) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (id != null)
                p.setString(1, id);
            return readBooks(c, p);
        }
    }

    private List<Book> readBooks(Connection c, PreparedStatement p) throws SQLException {
        List<Book> out = new ArrayList<>();
        try (ResultSet r = p.executeQuery()) {
            while (r.next()) {
                String id = r.getString("book_id");
                Category cat = new Category(r.getString("category_id"), r.getString("category_name"),
                        r.getString("category_description"));
                List<Author> authors = new ArrayList<>();
                try (PreparedStatement a = c.prepareStatement(
                        "SELECT a.author_id,a.name,a.biography FROM authors a JOIN book_authors ba ON ba.author_id=a.author_id WHERE ba.book_id=? ORDER BY a.name")) {
                    a.setString(1, id);
                    try (ResultSet ar = a.executeQuery()) {
                        while (ar.next())
                            authors.add(new Author(ar.getString("author_id"), ar.getString("name"),
                                    ar.getString("biography")));
                    }
                }
                out.add(new Book(id, r.getString("isbn"), r.getString("title"), authors, cat, r.getString("publisher"),
                        r.getInt("publication_year")));
            }
        }
        return out;
    }

    private void bindBook(PreparedStatement p, Book b) throws SQLException {
        p.setString(1, b.getBookId());
        p.setString(2, b.getIsbn());
        p.setString(3, b.getTitle());
        p.setString(4, b.getCategory().getCategoryId());
        p.setString(5, b.getPublisher());
        p.setInt(6, b.getPublicationYear());
    }

    private void writeAuthors(Connection c, Book b) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO book_authors(book_id,author_id) VALUES(?,?)")) {
            for (Author a : b.getAuthors()) {
                p.setString(1, b.getBookId());
                p.setString(2, a.getAuthorId());
                p.addBatch();
            }
            p.executeBatch();
        }
    }
}
