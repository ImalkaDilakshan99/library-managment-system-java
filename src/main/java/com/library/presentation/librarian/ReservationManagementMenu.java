package com.library.presentation.librarian;

import com.library.model.Reservation;
import com.library.model.ReservationStatus;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.service.ReservationService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian reservation management operations. */
public class ReservationManagementMenu {

    private final ReservationService reservationService;
    private final BookService bookService;
    private final MemberService memberService;

    public ReservationManagementMenu(
            ReservationService reservationService,
            BookService bookService,
            MemberService memberService) {
        if (reservationService == null || bookService == null || memberService == null) {
            throw new IllegalArgumentException("ReservationService, BookService, and MemberService are required.");
        }
        this.reservationService = reservationService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("RESERVATION MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Create Reservation");
            ConsoleUI.displayMenuOption("2.", "View All Reservations");
            ConsoleUI.displayMenuOption("3.", "View Reservations by Member");
            ConsoleUI.displayMenuOption("4.", "Search Reservation by ID");
            ConsoleUI.displayMenuOption("5.", "Cancel Reservation");
            ConsoleUI.displayMenuOption("6.", "Update Reservation Status");
            ConsoleUI.displayMenuOption("7.", "View Waiting Queue for Book");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::createReservation);
                case 2 -> ConsoleUI.runSafely(() -> showReservations(reservationService.getAllReservations()));
                case 3 -> ConsoleUI.runSafely(this::viewReservationsByMember);
                case 4 -> ConsoleUI.runSafely(this::searchReservationById);
                case 5 -> ConsoleUI.runSafely(this::cancelReservation);
                case 6 -> ConsoleUI.runSafely(this::updateReservationStatus);
                case 7 -> ConsoleUI.runSafely(this::viewBookQueue);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 7.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void createReservation() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Member ID: ");
        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        String reservationId = "RES-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        reservationService.createReservation(reservationId, memberId, bookId);
        ConsoleUI.showSuccess("Reservation created with ID " + reservationId + ".");
    }

    private void viewReservationsByMember() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Member ID: ");
        if (memberService.getMemberById(memberId).isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + memberId + ".");
            return;
        }
        showReservations(reservationService.getReservationsByMemberId(memberId));
    }

    private void searchReservationById() throws SQLException {
        String reservationId = ConsoleInput.getRequiredString("Reservation ID: ");
        Optional<Reservation> result = reservationService.getReservationById(reservationId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No reservation found with ID " + reservationId + ".");
        } else {
            ConsoleUI.displaySeparator();
            showReservation(result.get());
        }
    }

    private void cancelReservation() throws SQLException {
        String reservationId = ConsoleInput.getRequiredString("Reservation ID to cancel: ");
        Optional<Reservation> result = reservationService.getReservationById(reservationId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No reservation found with ID " + reservationId + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showReservation(result.get());
        if (!ConsoleInput.confirm("Cancel this reservation?")) {
            ConsoleUI.showInfo("Cancellation aborted.");
            return;
        }

        if (reservationService.cancelReservation(reservationId)) {
            ConsoleUI.showSuccess("Reservation cancelled.");
        } else {
            ConsoleUI.showError("Reservation could not be cancelled.");
        }
    }

    private void updateReservationStatus() throws SQLException {
        String reservationId = ConsoleInput.getRequiredString("Reservation ID to update: ");
        Optional<Reservation> result = reservationService.getReservationById(reservationId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No reservation found with ID " + reservationId + ".");
            return;
        }

        Reservation reservation = result.get();
        ConsoleUI.displaySeparator();
        showReservation(reservation);

        ReservationStatus newStatus = chooseStatus();
        LocalDate expiryDate = null;
        if (newStatus == ReservationStatus.READY_FOR_PICKUP) {
            expiryDate = ConsoleInput.getOptionalDate("Expiry date (YYYY-MM-DD, Enter for +3 days): ");
        }

        if (reservationService.updateReservationStatus(reservationId, newStatus, expiryDate)) {
            ConsoleUI.showSuccess("Reservation status updated to " + newStatus + ".");
        } else {
            ConsoleUI.showError("Reservation status could not be updated.");
        }
    }

    private void viewBookQueue() throws SQLException {
        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        if (bookService.getBookById(bookId).isEmpty()) {
            ConsoleUI.showInfo("No book found with ID " + bookId + ".");
            return;
        }
        Optional<Reservation> next = reservationService.getNextReservation(bookId);
        if (next.isPresent()) {
            ConsoleUI.showInfo("Next waiting reservation: " + next.get().getReservationId()
                    + " (Member: " + next.get().getMember().getName() + ")");
        }
        showReservations(reservationService.getReservationsByBookId(bookId));
    }

    private ReservationStatus chooseStatus() {
        ReservationStatus[] statuses = ReservationStatus.values();
        ConsoleUI.showInfo("Reservation statuses:");
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, statuses[i]);
        }
        while (true) {
            int choice = ConsoleInput.getInt("Select new status number: ");
            if (choice >= 1 && choice <= statuses.length) {
                return statuses[choice - 1];
            }
            ConsoleUI.showError("Choose a valid status number.");
        }
    }

    private void showReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            ConsoleUI.showInfo("No reservations found.");
            return;
        }
        ConsoleUI.displaySeparator();
        reservations.forEach(this::showReservation);
    }

    private void showReservation(Reservation reservation) {
        String memberLabel = reservation.getMember() != null
                ? reservation.getMember().getName() + " (" + reservation.getMember().getMemberId() + ")"
                : "(unknown)";
        String bookLabel = reservation.getBook() != null
                ? reservation.getBook().getTitle() + " (" + reservation.getBook().getBookId() + ")"
                : "(unknown)";
        String expiry = reservation.getExpiryDate() != null
                ? reservation.getExpiryDate().toString()
                : "N/A";

        System.out.printf("Reservation ID: %s | Status: %s%n",
                reservation.getReservationId(), reservation.getStatus());
        System.out.printf("Member: %s%n", memberLabel);
        System.out.printf("Book: %s%n", bookLabel);
        System.out.printf("Reserved Date: %s | Expiry Date: %s%n",
                reservation.getReservationDate(), expiry);
        ConsoleUI.displaySeparator();
    }
}
