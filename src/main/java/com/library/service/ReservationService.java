package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Reservation;
import com.library.model.ReservationStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.ReservationRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * ReservationService handles business logic related to book reservations.
 *
 * Responsibilities:
 * - Create reservations
 * - Cancel reservations
 * - Update reservation statuses
 * - Retrieve reservations
 * - Retrieve member and book reservations
 * - Manage reservation queues
 */
public class ReservationService {

    private static final int PICKUP_EXPIRY_DAYS = 3;

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final BookCopyRepository bookCopyRepository;

    // Constructor injection
    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BookCopyRepository bookCopyRepository) {

        if (reservationRepository == null ||
                bookRepository == null ||
                memberRepository == null ||
                bookCopyRepository == null) {

            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.bookCopyRepository = bookCopyRepository;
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
        if (reservationRepository.findReservationById(reservationId).isPresent()) {
            throw new IllegalArgumentException(
                    "Reservation already exists with ID: " + reservationId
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

        // Check existing active reservation for the same member and book
        boolean alreadyReserved =
                reservationRepository.findReservationsByMemberId(memberId)
                        .stream()
                        .anyMatch(reservation ->
                                reservation.getBook().getBookId().equals(bookId)
                                        && (reservation.getStatus() == ReservationStatus.WAITING
                                        || reservation.getStatus() == ReservationStatus.READY_FOR_PICKUP)
                        );

        if (alreadyReserved) {
            throw new IllegalArgumentException(
                    "You already have an active reservation for this book."
            );
        }

        // Reservation is intended for unavailable books.
        if (bookCopyRepository.countAvailableByBookId(bookId) > 0) {
            throw new IllegalArgumentException(
                    "This book is currently available. You can borrow it directly."
            );
        }

        Reservation reservation = new Reservation(
                reservationId,
                member,
                book,
                LocalDate.now()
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
                reservationRepository.findReservationById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Reservation not found: " + reservationId
                        ));

        if (reservation.getStatus() != ReservationStatus.WAITING
                && reservation.getStatus() != ReservationStatus.READY_FOR_PICKUP) {
            throw new IllegalArgumentException(
                    "Only active reservations (WAITING or READY_FOR_PICKUP) can be cancelled."
            );
        }

        reservation.setStatus(ReservationStatus.CANCELLED);

        return reservationRepository.updateReservation(reservation);
    }

    /**
     * Update the status of an existing reservation.
     */
    public boolean updateReservationStatus(
            String reservationId,
            ReservationStatus newStatus,
            LocalDate expiryDate) throws SQLException {

        validateId(reservationId, "Reservation ID");

        if (newStatus == null) {
            throw new IllegalArgumentException("Reservation status is required.");
        }

        Reservation reservation =
                reservationRepository.findReservationById(reservationId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Reservation not found: " + reservationId
                        ));

        ReservationStatus currentStatus = reservation.getStatus();
        if (currentStatus == ReservationStatus.COMPLETED
                || currentStatus == ReservationStatus.CANCELLED
                || currentStatus == ReservationStatus.EXPIRED) {
            throw new IllegalArgumentException(
                    "Cannot change status of a " + currentStatus + " reservation."
            );
        }

        if (expiryDate != null && expiryDate.isBefore(reservation.getReservationDate())) {
            throw new IllegalArgumentException(
                    "Expiry date cannot be before the reservation date."
            );
        }

        reservation.setStatus(newStatus);
        if (newStatus == ReservationStatus.READY_FOR_PICKUP) {
            reservation.setExpiryDate(
                    expiryDate != null ? expiryDate : LocalDate.now().plusDays(PICKUP_EXPIRY_DAYS)
            );
        } else if (expiryDate != null) {
            reservation.setExpiryDate(expiryDate);
        }

        return reservationRepository.updateReservation(reservation);
    }

    /**
     * Update the status of an existing reservation using default expiry rules.
     */
    public boolean updateReservationStatus(
            String reservationId,
            ReservationStatus newStatus) throws SQLException {

        return updateReservationStatus(reservationId, newStatus, null);
    }

    /**
     * Find reservation by ID.
     */
    public Optional<Reservation> getReservationById(
            String reservationId) throws SQLException {

        validateId(reservationId, "Reservation ID");

        return reservationRepository.findReservationById(reservationId);
    }

    /**
     * Retrieve all reservations.
     */
    public List<Reservation> getAllReservations()
            throws SQLException {

        return reservationRepository.findAllReservations();
    }

    /**
     * Retrieve reservations belonging to a member.
     */
    public List<Reservation> getReservationsByMemberId(
            String memberId) throws SQLException {

        validateId(memberId, "Member ID");

        return reservationRepository.findReservationsByMemberId(memberId);
    }

    /**
     * Retrieve reservations for a particular book.
     */
    public List<Reservation> getReservationsByBookId(
            String bookId) throws SQLException {

        validateId(bookId, "Book ID");

        return reservationRepository.findAllReservations()
                .stream()
                .filter(reservation -> reservation.getBook().getBookId().equals(bookId))
                .toList();
    }

    /**
     * Retrieve waiting reservations.
     */
    public List<Reservation> getWaitingReservations()
            throws SQLException {

        return reservationRepository.findAllReservations()
                .stream()
                .filter(reservation ->
                        reservation.getStatus() == ReservationStatus.WAITING
                )
                .toList();
    }

    /**
     * Get the next member waiting for a particular book in FIFO order.
     */
    public Optional<Reservation> getNextReservation(String bookId)
            throws SQLException {

        validateId(bookId, "Book ID");

        return reservationRepository.findAllReservations()
                .stream()
                .filter(reservation ->
                        reservation.getBook().getBookId().equals(bookId)
                                && reservation.getStatus() == ReservationStatus.WAITING
                )
                .min(Comparator.comparing(Reservation::getReservationDate));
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
