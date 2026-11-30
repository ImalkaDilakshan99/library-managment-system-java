package com.library.repository.mysql;

import com.library.database.DatabaseConnection;
import com.library.model.Fine;
import com.library.model.Loan;
import com.library.repository.FineRepository;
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
 * MySQL-backed implementation of {@link FineRepository}.
 */
public class MySQLFineRepository implements FineRepository {

    private final DatabaseConnection databaseConnection;

    public MySQLFineRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Fine save(Fine fine) {
        String sql = "INSERT INTO fines (loan_id, amount, paid, issued_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, fine.getLoan().getId());
            stmt.setBigDecimal(2, fine.getAmount());
            stmt.setBoolean(3, fine.isPaid());
            stmt.setDate(4, Date.valueOf(fine.getIssuedDate()));
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    fine.setId(keys.getInt(1));
                }
            }
            return fine;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save fine", e);
        }
    }

    @Override
    public Optional<Fine> findById(int id) {
        String sql = "SELECT id, loan_id, amount, paid, issued_date FROM fines WHERE id = ?";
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
            throw new IllegalStateException("Failed to find fine by id", e);
        }
    }

    @Override
    public List<Fine> findUnpaidByMemberId(int memberId) {
        String sql = "SELECT f.id, f.loan_id, f.amount, f.paid, f.issued_date "
                + "FROM fines f JOIN loans l ON f.loan_id = l.id "
                + "WHERE l.member_id = ? AND f.paid = FALSE";
        List<Fine> fines = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    fines.add(mapRow(rs));
                }
            }
            return fines;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load unpaid fines", e);
        }
    }

    @Override
    public List<Fine> findAll() {
        String sql = "SELECT id, loan_id, amount, paid, issued_date FROM fines";
        List<Fine> fines = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                fines.add(mapRow(rs));
            }
            return fines;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load fines", e);
        }
    }

    private Fine mapRow(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("loan_id"));

        return new Fine(
                rs.getInt("id"),
                loan,
                rs.getBigDecimal("amount"),
                rs.getBoolean("paid"),
                rs.getDate("issued_date").toLocalDate()
        );
    }
}
