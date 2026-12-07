package com.library.presentation.member;

import com.library.model.Member;
import com.library.model.Reservation;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.MemberService;
import com.library.service.ReservationService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for member reservation operations. */
public class MemberReservationMenu {

    private final ReservationService reservationService;
    private final MemberService memberService;

    public MemberReservationMenu(
            ReservationService reservationService,
            MemberService memberService) {
        if (reservationService == null || memberService == null) {
            throw new IllegalArgumentException("ReservationService and MemberService are required.");
        }
        this.reservationService = reservationService;
        this.memberService = memberService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("MEMBER RESERVATIONS");
            ConsoleUI.displayMenuOption("1.", "Reserve a Book");
            ConsoleUI.displayMenuOption("2.", "View My Reservations");
            ConsoleUI.displayMenuOption("3.", "Cancel a Reservation");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::reserveBook);
                case 2 -> ConsoleUI.runSafely(this::viewPersonalReservations);
                case 3 -> ConsoleUI.runSafely(this::cancelReservation);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 3.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void reserveBook() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }
        String bookId = ConsoleInput.getRequiredString("Enter Book ID to reserve: ");
        String reservationId = "RES-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        reservationService.createReservation(reservationId, member.getMemberId(), bookId);
        ConsoleUI.showSuccess("Reservation created with ID " + reservationId + ".");
    }

    private void viewPersonalReservations() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }
        showReservations(reservationService.getReservationsByMemberId(member.getMemberId()));
    }

    private void cancelReservation() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }
        List<Reservation> reservations = reservationService.getReservationsByMemberId(member.getMemberId());
        if (reservations.isEmpty()) {
            ConsoleUI.showInfo("You have no reservations.");
            return;
        }
        showReservations(reservations);

        String reservationId = ConsoleInput.getRequiredString("Enter Reservation ID to cancel: ");
        Optional<Reservation> target = reservationService.getReservationById(reservationId);
        if (target.isEmpty() || !target.get().getMember().getMemberId().equals(member.getMemberId())) {
            ConsoleUI.showError("No matching reservation found for member " + member.getMemberId() + ".");
            return;
        }

        if (!ConsoleInput.confirm("Cancel reservation " + reservationId + "?")) {
            ConsoleUI.showInfo("Cancellation aborted.");
            return;
        }

        if (reservationService.cancelReservation(reservationId)) {
            ConsoleUI.showSuccess("Reservation cancelled.");
        } else {
            ConsoleUI.showError("Reservation could not be cancelled.");
        }
    }

    private Member promptAndValidateMember() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Enter your Member ID: ");
        Optional<Member> member = memberService.getMemberById(memberId);
        if (member.isEmpty()) {
            ConsoleUI.showError("Member not found with ID " + memberId + ".");
            return null;
        }
        return member.get();
    }

    private void showReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            ConsoleUI.showInfo("No reservations found.");
            return;
        }
        ConsoleUI.displaySeparator();
        for (Reservation reservation : reservations) {
            String bookTitle = reservation.getBook() != null ? reservation.getBook().getTitle() : "(unknown)";
            String bookId = reservation.getBook() != null ? reservation.getBook().getBookId() : "-";
            String expiry = reservation.getExpiryDate() != null ? reservation.getExpiryDate().toString() : "N/A";

            System.out.printf("Reservation ID: %s | Status: %s%n",
                    reservation.getReservationId(), reservation.getStatus());
            System.out.printf("Book: %s (ID: %s)%n", bookTitle, bookId);
            System.out.printf("Reserved: %s | Expiry: %s%n",
                    reservation.getReservationDate(), expiry);
            ConsoleUI.displaySeparator();
        }
    }
}
