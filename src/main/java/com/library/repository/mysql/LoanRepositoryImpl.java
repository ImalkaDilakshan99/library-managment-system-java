package com.library.repository.mysql;

import com.library.model.*;
import com.library.repository.LoanRepository;
import java.sql.*;
import java.util.*;

public class LoanRepositoryImpl extends JdbcRepositorySupport implements LoanRepository {
    private static final String SELECT = "SELECT l.*,m.name member_name,m.email,m.phone,m.address,m.registered_date, c.book_id,c.status copy_status,b.isbn,b.title,b.publisher,b.publication_year,b.category_id, cat.name category_name,cat.description category_description FROM loans l JOIN members m ON m.member_id=l.member_id JOIN book_copies c ON c.copy_id=l.copy_id JOIN books b ON b.book_id=c.book_id JOIN categories cat ON cat.category_id=b.category_id";

    @Override
    public boolean addLoan(Loan l) {
        return update(
                "INSERT INTO loans(loan_id,member_id,copy_id,borrow_date,due_date,return_date,status) VALUES(?,?,?,?,?,?,?)",
                l);
    }

    @Override
    public boolean updateLoan(Loan l) {
        return update("UPDATE loans SET due_date=?,return_date=?,status=? WHERE loan_id=?", l);
    }

    private boolean update(String sql, Loan l) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (sql.startsWith("INSERT")) {
                p.setString(1, l.getLoanId());
                p.setString(2, l.getMember().getMemberId());
                p.setString(3, l.getBookCopy().getCopyId());
                p.setDate(4, java.sql.Date.valueOf(l.getBorrowDate()));
                p.setDate(5, java.sql.Date.valueOf(l.getDueDate()));
                p.setDate(6, l.getReturnDate() == null ? null : java.sql.Date.valueOf(l.getReturnDate()));
                p.setString(7, l.getStatus().name());
            } else {
                p.setDate(1, java.sql.Date.valueOf(l.getDueDate()));
                p.setDate(2, l.getReturnDate() == null ? null : java.sql.Date.valueOf(l.getReturnDate()));
                p.setString(3, l.getStatus().name());
                p.setString(4, l.getLoanId());
            }
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("saving loan", e);
        }
    }

    @Override
    public Optional<Loan> findLoanById(String id) {
        return query(SELECT + " WHERE l.loan_id=?", id).stream().findFirst();
    }

    @Override
    public List<Loan> findAllLoans() {
        return query(SELECT + " ORDER BY l.borrow_date DESC", null);
    }

    @Override
    public List<Loan> findLoansByMemberId(String id) {
        return query(SELECT + " WHERE l.member_id=? ORDER BY l.borrow_date DESC", id);
    }

    @Override
    public List<Loan> findActiveLoans() {
        return query(SELECT + " WHERE l.status IN ('ACTIVE','OVERDUE') ORDER BY l.due_date", null);
    }

    private List<Loan> query(String sql, String id) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (id != null)
                p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                List<Loan> out = new ArrayList<>();
                while (r.next()) {
                    Member m = new Member(r.getString("member_id"), r.getString("member_name"), r.getString("email"),
                            r.getString("phone"), r.getString("address"), r.getDate("registered_date").toLocalDate());
                    Category cat = new Category(r.getString("category_id"), r.getString("category_name"),
                            r.getString("category_description"));
                    Optional<Book> storedBook = new BookRepositoryImpl().findById(r.getString("book_id"));
                    Book b = storedBook.isPresent() ? storedBook.get()
                            : new Book(r.getString("book_id"), r.getString("isbn"), r.getString("title"), List.of(),
                                    cat, r.getString("publisher"), r.getInt("publication_year"));
                    BookCopy copy = new BookCopy(r.getString("copy_id"), b,
                            CopyStatus.valueOf(r.getString("copy_status")));
                    Loan l = new Loan(r.getString("loan_id"), m, copy, r.getDate("borrow_date").toLocalDate(),
                            r.getDate("due_date").toLocalDate());
                    if (r.getDate("return_date") != null)
                        l.setReturnDate(r.getDate("return_date").toLocalDate());
                    l.setStatus(LoanStatus.valueOf(r.getString("status")));
                    out.add(l);
                }
                return out;
            }
        } catch (SQLException e) {
            throw databaseError("reading loans", e);
        }
    }
}
