package com.library.repository.mysql;

import com.library.database.DatabaseConnection;
import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.LoanRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL-backed implementation of {@link LoanRepository}.
 */
public class MySQLLoanRepository implements LoanRepository {

    private final DatabaseConnection databaseConnection;

    public MySQLLoanRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Loan save(Loan loan) {
        String sql = "INSERT INTO loans (book_copy_id, member_id, loan_date, due_date, return_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, loan.getBookCopy().getId());
            stmt.setInt(2, loan.getMember().getId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));
            stmt.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setId(keys.getInt(1));
                }
            }
            return loan;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save loan", e);
        }
    }

    @Override
    public Optional<Loan> findById(int id) {
        String sql = "SELECT id, book_copy_id, member_id, loan_date, due_date, return_date FROM loans WHERE id = ?";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find loan by id", e);
        }
    }

    @Override
    public List<Loan> findActiveByMemberId(int memberId) {
        String sql = "SELECT id, book_copy_id, member_id, loan_date, due_date, return_date FROM loans WHERE member_id = ? AND return_date IS NULL";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
            return loans;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load active loans", e);
        }
    }

    @Override
    public List<Loan> findAll() {
        String sql = "SELECT id, book_copy_id, member_id, loan_date, due_date, return_date FROM loans";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                loans.add(mapRow(rs));
            }
            return loans;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load loans", e);
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        BookCopy copy = new BookCopy();
        copy.setId(rs.getInt("book_copy_id"));

        Member member = new Member();
        member.setId(rs.getInt("member_id"));

        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setBookCopy(copy);
        loan.setMember(member);
        loan.setLoanDate(rs.getDate("loan_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            loan.setReturnDate(returnDate.toLocalDate());
        }
        return loan;
    }
}
