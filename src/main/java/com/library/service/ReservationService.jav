
package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Reservation;
import com.library.model.ReservationStatus;

import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.ReservationRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ReservationService handles business logic related to book reservations.
 *
 * Responsibilities:
 * - Create reservations
 * - Cancel reservations
 * - Retrieve reservations
 * - Check reservation status
 * - Retrieve member reservations
 * - Manage reservation queues
 */
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    // Constructor injection
    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository) {

        if (reservationRepository == null ||
                bookRepository == null ||
                memberRepository == null) {

            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    /**
     * Create a new book reservation.
     */
    public void createReservation(
            String reservationId,
            String memberId,
            String bookId) throws SQLException {

        validateId(reservationId, "Reservation ID");
        validateId(memberId, "Member ID");
        validateId(bookId, "Book ID");

        // Check duplicate reservation ID
        if (reservationRepository.findById(reservationId).isPresent()) {
            throw new IllegalArgumentException(
                    "Reservation already exists with ID: "
                            + reservationId
            );
        }

        // Find member
        Member member = memberRepository.findMemberById(memberId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Member not found: " + memberId
                ));

        // Find book
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Book not found: " + bookId
                ));

        // Check existing active reservation
        boolean alreadyReserved =
                reservationRepository.findByMemberId(memberId)
                        .stream()
                        .anyMatch(reservation ->
                                reservation.getBook().getBookId()
                                        .equals(bookId)
                                && reservation.getStatus()
                                        == ReservationStatus.PENDING
                        );

        if (alreadyReserved) {
            throw new IllegalArgumentException(
                    "You already have a pending reservation for this book."
            );
        }

        // Check whether book is already available
        // Reservation is intended for unavailable books.
        if (reservationRepository.isBookAvailable(bookId)) {
            throw new IllegalArgumentException(
                    "This book is currently available. "
                            + "You can borrow it directly."
            );
        }

        // Create reservation
        Reservation reservation = new Reservation(
                reservationId,
                member,
                book,
                LocalDate.now(),
                ReservationStatus.PENDING
        );

        reservationRepository.addReservation(reservation);
    }

    /**
     * Cancel an existing reservation.
     */
    public boolean cancelReservation(String reservationId)
            throws SQLException {

        validateId(reservationId, "Reservation ID");

        Reservation reservation =
                reservationRepository.findById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Reservation not found: " + reservationId
                        ));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending reservations can be cancelled."
            );
        }

        reservation.setStatus(ReservationStatus.CANCELLED);

        return reservationRepository.updateReservation(reservation);
    }

    /**
     * Find reservation by ID.
     */
    public Optional<Reservation> getReservationById(
            String reservationId) throws SQLException {

        validateId(reservationId, "Reservation ID");

        return reservationRepository.findById(reservationId);
    }

    /**
     * Retrieve all reservations.
     */
    public List<Reservation> getAllReservations()
            throws SQLException {

        return reservationRepository.findAll();
    }

    /**
     * Retrieve reservations belonging to a member.
     */
    public List<Reservation> getReservationsByMemberId(
            String memberId) throws SQLException {

        validateId(memberId, "Member ID");

        return reservationRepository.findByMemberId(memberId);
    }

    /**
     * Retrieve reservations for a particular book.
     */
    public List<Reservation> getReservationsByBookId(
            String bookId) throws SQLException {

        validateId(bookId, "Book ID");

        return reservationRepository.findByBookId(bookId);
    }

    /**
     * Retrieve pending reservations.
     */
    public List<Reservation> getPendingReservations()
            throws SQLException {

        return reservationRepository.findAll()
                .stream()
                .filter(reservation ->
                        reservation.getStatus()
                                == ReservationStatus.PENDING
                )
                .toList();
    }

    /**
     * Get the next member waiting for a particular book.
     *
     * The repository should return reservations in FIFO order.
     */
    public Optional<Reservation> getNextReservation(String bookId)
            throws SQLException {

        validateId(bookId, "Book ID");

        return reservationRepository.findNextPendingReservation(bookId);
    }

    /**
     * Validate IDs.
     */
    private void validateId(String id, String fieldName) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }
    }
}
