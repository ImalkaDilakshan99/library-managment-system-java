package com.library.repository.mysql;

import com.library.model.*;
import com.library.repository.FineRepository;
import java.sql.*;
import java.util.*;

public class FineRepositoryImpl extends JdbcRepositorySupport implements FineRepository {
    private static final String SELECT = "SELECT f.*,l.member_id FROM fines f JOIN loans l ON l.loan_id=f.loan_id";

    @Override
    public boolean addFine(Fine f) {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement(
                        "INSERT INTO fines(fine_id,loan_id,amount,assessed_date,paid_date,status) VALUES(?,?,?,?,?,?)")) {
            p.setString(1, f.getFineId());
            p.setString(2, f.getLoan().getLoanId());
            p.setBigDecimal(3, f.getAmount());
            p.setDate(4, java.sql.Date.valueOf(f.getAssessedDate()));
            p.setDate(5, f.getPaidDate() == null ? null : java.sql.Date.valueOf(f.getPaidDate()));
            p.setString(6, f.getStatus().name());
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("adding fine", e);
        }
    }

    @Override
    public boolean updateFine(Fine f) {
        try (Connection c = getConnection();
                PreparedStatement p = c
                        .prepareStatement("UPDATE fines SET amount=?,paid_date=?,status=? WHERE fine_id=?")) {
            p.setBigDecimal(1, f.getAmount());
            p.setDate(2, f.getPaidDate() == null ? null : java.sql.Date.valueOf(f.getPaidDate()));
            p.setString(3, f.getStatus().name());
            p.setString(4, f.getFineId());
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("updating fine", e);
        }
    }

    @Override
    public Optional<Fine> findFineById(String id) {
        return query(SELECT + " WHERE f.fine_id=?", id).stream().findFirst();
    }

    @Override
    public List<Fine> findAllFines() {
        return query(SELECT + " ORDER BY f.assessed_date DESC", null);
    }

    @Override
    public List<Fine> findFinesByMemberId(String id) {
        return query(SELECT + " WHERE l.member_id=? ORDER BY f.assessed_date DESC", id);
    }

    private List<Fine> query(String sql, String id) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (id != null)
                p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                List<Fine> out = new ArrayList<>();
                while (r.next()) {
                    Loan loan = new LoanRepositoryImpl().findLoanById(r.getString("loan_id")).orElse(null);
                    Fine f = new Fine(r.getString("fine_id"), loan, r.getBigDecimal("amount"),
                            r.getDate("assessed_date").toLocalDate());
                    if (r.getDate("paid_date") != null)
                        f.setPaidDate(r.getDate("paid_date").toLocalDate());
                    f.setStatus(FineStatus.valueOf(r.getString("status")));
                    out.add(f);
                }
                return out;
            }
        } catch (SQLException e) {
            throw databaseError("reading fines", e);
        }
    }
}
