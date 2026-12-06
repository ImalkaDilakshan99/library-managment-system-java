package com.library.repository.mysql;

import com.library.model.Author;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.Category;
import com.library.model.CopyStatus;
import com.library.repository.BookCopyRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookCopyRepositoryImpl extends JdbcRepositorySupport
        implements BookCopyRepository {

    private static final String SELECT_BOOK_COPIES =
            "SELECT bc.copy_id, bc.status, b.book_id, b.isbn, b.title, "
                    + "b.publisher, b.publication_year, c.category_id, "
                    + "c.name AS category_name, "
                    + "c.description AS category_description "
                    + "FROM book_copies bc "
                    + "JOIN books b ON b.book_id = bc.book_id "
                    + "JOIN categories c ON c.category_id = b.category_id";

    @Override
    public void addBookCopy(BookCopy bookCopy) throws SQLException {
        String sql =
                "INSERT INTO book_copies(copy_id, book_id, status) VALUES(?, ?, ?)";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookCopy.getCopyId());
            statement.setString(2, bookCopy.getBook().getBookId());
            statement.setString(3, bookCopy.getStatus().name());
            statement.executeUpdate();
        }
    }

    @Override
    public boolean updateBookCopy(BookCopy bookCopy) throws SQLException {
        String sql =
                "UPDATE book_copies SET book_id = ?, status = ? WHERE copy_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookCopy.getBook().getBookId());
            statement.setString(2, bookCopy.getStatus().name());
            statement.setString(3, bookCopy.getCopyId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteBookCopy(String copyId) throws SQLException {
        String sql = "DELETE FROM book_copies WHERE copy_id = ?";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copyId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<BookCopy> findById(String copyId) throws SQLException {
        return queryBookCopies(
                SELECT_BOOK_COPIES + " WHERE bc.copy_id = ?", copyId
        ).stream().findFirst();
    }

    @Override
    public List<BookCopy> findByBookId(String bookId) throws SQLException {
        return queryBookCopies(
                SELECT_BOOK_COPIES
                        + " WHERE b.book_id = ? ORDER BY bc.copy_id",
                bookId
        );
    }

    @Override
    public List<BookCopy> findAll() throws SQLException {
        return queryBookCopies(
                SELECT_BOOK_COPIES + " ORDER BY b.title, bc.copy_id", null
        );
    }

    @Override
    public List<BookCopy> findAvailableByBookId(String bookId)
            throws SQLException {
        return queryBookCopies(
                SELECT_BOOK_COPIES
                        + " WHERE b.book_id = ? AND bc.status = 'AVAILABLE' "
                        + "ORDER BY bc.copy_id",
                bookId
        );
    }

    @Override
    public int countAvailableByBookId(String bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM book_copies "
                + "WHERE book_id = ? AND status = 'AVAILABLE'";

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private List<BookCopy> queryBookCopies(String sql, String parameter)
            throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }

            return readBookCopies(connection, statement);
        }
    }

    private List<BookCopy> readBookCopies(
            Connection connection,
            PreparedStatement statement) throws SQLException {
        List<BookCopy> bookCopies = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String bookId = resultSet.getString("book_id");
                Category category = new Category(
                        resultSet.getString("category_id"),
                        resultSet.getString("category_name"),
                        resultSet.getString("category_description")
                );
                Book book = new Book(
                        bookId,
                        resultSet.getString("isbn"),
                        resultSet.getString("title"),
                        readAuthors(connection, bookId),
                        category,
                        resultSet.getString("publisher"),
                        resultSet.getInt("publication_year")
                );
                bookCopies.add(new BookCopy(
                        resultSet.getString("copy_id"),
                        book,
                        CopyStatus.valueOf(resultSet.getString("status"))
                ));
            }
        }

        return bookCopies;
    }

    private List<Author> readAuthors(Connection connection, String bookId)
            throws SQLException {
        String sql = "SELECT a.author_id, a.name, a.biography "
                + "FROM authors a "
                + "JOIN book_authors ba ON ba.author_id = a.author_id "
                + "WHERE ba.book_id = ? ORDER BY a.name";
        List<Author> authors = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    authors.add(new Author(
                            resultSet.getString("author_id"),
                            resultSet.getString("name"),
                            resultSet.getString("biography")
                    ));
                }
            }
        }

        return authors;
    }
}
