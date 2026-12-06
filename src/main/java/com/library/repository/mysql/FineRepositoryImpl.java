package com.library.repository.mysql;

import com.library.model.*;
import com.library.repository.FineRepository;
import java.sql.*;
import java.util.*;

public class FineRepositoryImpl extends JdbcRepositorySupport implements FineRepository {
    private static final String SELECT = "SELECT f.*,l.member_id FROM fines f JOIN loans l ON l.loan_id=f.loan_id";

    @Override
    public void addFine(Fine f) throws SQLException {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement(
                        "INSERT INTO fines(fine_id,loan_id,amount,paid_amount,assessed_date,paid_date,status) VALUES(?,?,?,?,?,?,?)")) {
            p.setString(1, f.getFineId());
            p.setString(2, f.getLoan().getLoanId());
            p.setBigDecimal(3, f.getAmount());
            p.setBigDecimal(4, f.getPaidAmount());
            p.setDate(5, java.sql.Date.valueOf(f.getAssessedDate()));
            p.setDate(6, f.getPaidDate() == null ? null : java.sql.Date.valueOf(f.getPaidDate()));
            p.setString(7, f.getStatus().name());
            p.executeUpdate();
        }
    }

    @Override
    public boolean updateFine(Fine f) throws SQLException {
        try (Connection c = getConnection();
                PreparedStatement p = c
                        .prepareStatement("UPDATE fines SET amount=?,paid_amount=?,paid_date=?,status=? WHERE fine_id=?")) {
            p.setBigDecimal(1, f.getAmount());
            p.setBigDecimal(2, f.getPaidAmount());
            p.setDate(3, f.getPaidDate() == null ? null : java.sql.Date.valueOf(f.getPaidDate()));
            p.setString(4, f.getStatus().name());
            p.setString(5, f.getFineId());
            return p.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Fine> findFineById(String id) throws SQLException {
        return query(SELECT + " WHERE f.fine_id=?", id).stream().findFirst();
    }

    @Override
    public Optional<Fine> findByLoanId(String loanId) throws SQLException {
        return query(SELECT + " WHERE f.loan_id=?", loanId).stream().findFirst();
    }

    @Override
    public List<Fine> findAllFines() throws SQLException {
        return query(SELECT + " ORDER BY f.assessed_date DESC", null);
    }

    @Override
    public List<Fine> findByMemberId(String id) throws SQLException {
        return query(SELECT + " WHERE l.member_id=? ORDER BY f.assessed_date DESC", id);
    }

    private List<Fine> query(String sql, String id) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (id != null)
                p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                List<Fine> out = new ArrayList<>();
                while (r.next()) {
                    String fineId = r.getString("fine_id");
                    Loan loan = new LoanRepositoryImpl()
                            .findLoanById(r.getString("loan_id"))
                            .orElseThrow(() -> new SQLException(
                                    "Loan not found for fine: " + fineId
                            ));
                    java.sql.Date paidDate = r.getDate("paid_date");
                    Fine f = new Fine(
                            r.getString("fine_id"),
                            loan,
                            r.getBigDecimal("amount"),
                            r.getBigDecimal("paid_amount"),
                            r.getDate("assessed_date").toLocalDate(),
                            paidDate == null ? null : paidDate.toLocalDate(),
                            FineStatus.valueOf(r.getString("status"))
                    );
                    out.add(f);
                }
                return out;
            }
        }
    }
}
