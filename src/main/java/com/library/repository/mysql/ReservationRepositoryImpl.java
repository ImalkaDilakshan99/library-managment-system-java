package com.library.repository.mysql;

import com.library.model.*;
import com.library.repository.ReservationRepository;
import java.sql.*;
import java.util.*;

public class ReservationRepositoryImpl extends JdbcRepositorySupport implements ReservationRepository {
    private static final String SELECT = "SELECT r.*,m.name member_name,m.email,m.phone,m.address,m.registered_date,b.isbn,b.title,b.publisher,b.publication_year,b.category_id,cat.name category_name,cat.description category_description FROM reservations r JOIN members m ON m.member_id=r.member_id JOIN books b ON b.book_id=r.book_id JOIN categories cat ON cat.category_id=b.category_id";

    @Override
    public boolean addReservation(Reservation r) {
        return save(
                "INSERT INTO reservations(reservation_id,member_id,book_id,reservation_date,expiry_date,status) VALUES(?,?,?,?,?,?)",
                r);
    }

    @Override
    public boolean updateReservation(Reservation r) {
        return save("UPDATE reservations SET expiry_date=?,status=? WHERE reservation_id=?", r);
    }

    private boolean save(String sql, Reservation r) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (sql.startsWith("INSERT")) {
                p.setString(1, r.getReservationId());
                p.setString(2, r.getMember().getMemberId());
                p.setString(3, r.getBook().getBookId());
                p.setDate(4, java.sql.Date.valueOf(r.getReservationDate()));
                p.setDate(5, r.getExpiryDate() == null ? null : java.sql.Date.valueOf(r.getExpiryDate()));
                p.setString(6, r.getStatus().name());
            } else {
                p.setDate(1, r.getExpiryDate() == null ? null : java.sql.Date.valueOf(r.getExpiryDate()));
                p.setString(2, r.getStatus().name());
                p.setString(3, r.getReservationId());
            }
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("saving reservation", e);
        }
    }

    @Override
    public boolean deleteReservation(String id) {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM reservations WHERE reservation_id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("deleting reservation", e);
        }
    }

    @Override
    public Optional<Reservation> findReservationById(String id) {
        return query(SELECT + " WHERE r.reservation_id=?", id).stream().findFirst();
    }

    @Override
    public List<Reservation> findAllReservations() {
        return query(SELECT + " ORDER BY r.reservation_date", null);
    }

    @Override
    public List<Reservation> findReservationsByMemberId(String id) {
        return query(SELECT + " WHERE r.member_id=? ORDER BY r.reservation_date", id);
    }

    private List<Reservation> query(String sql, String id) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (id != null)
                p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                List<Reservation> out = new ArrayList<>();
                while (r.next()) {
                    Member m = new Member(r.getString("member_id"), r.getString("member_name"), r.getString("email"),
                            r.getString("phone"), r.getString("address"), r.getDate("registered_date").toLocalDate());
                    Category cat = new Category(r.getString("category_id"), r.getString("category_name"),
                            r.getString("category_description"));
                    Optional<Book> storedBook = new BookRepositoryImpl().findById(r.getString("book_id"));
                    Book b = storedBook.isPresent() ? storedBook.get()
                            : new Book(r.getString("book_id"), r.getString("isbn"), r.getString("title"), List.of(),
                                    cat, r.getString("publisher"), r.getInt("publication_year"));
                    Reservation x = new Reservation(r.getString("reservation_id"), m, b,
                            r.getDate("reservation_date").toLocalDate());
                    if (r.getDate("expiry_date") != null)
                        x.setExpiryDate(r.getDate("expiry_date").toLocalDate());
                    x.setStatus(ReservationStatus.valueOf(r.getString("status")));
                    out.add(x);
                }
                return out;
            }
        } catch (SQLException e) {
            throw databaseError("reading reservations", e);
        }
    }
}
