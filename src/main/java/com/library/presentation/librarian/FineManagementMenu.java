package com.library.presentation.librarian;

import com.library.model.Fine;
import com.library.model.Loan;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.FineService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian fine management operations. */
public class FineManagementMenu {

    private final FineService fineService;
    private final LoanService loanService;
    private final MemberService memberService;

    public FineManagementMenu(
            FineService fineService,
            LoanService loanService,
            MemberService memberService) {
        if (fineService == null || loanService == null || memberService == null) {
            throw new IllegalArgumentException("FineService, LoanService, and MemberService are required.");
        }
        this.fineService = fineService;
        this.loanService = loanService;
        this.memberService = memberService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("FINE MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "View All Fines");
            ConsoleUI.displayMenuOption("2.", "View Fines by Member");
            ConsoleUI.displayMenuOption("3.", "Calculate / Assess Fine for Loan");
            ConsoleUI.displayMenuOption("4.", "View Unpaid Fines");
            ConsoleUI.displayMenuOption("5.", "Record Fine Payment");
            ConsoleUI.displayMenuOption("6.", "View Fine by ID");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(() -> showFines(fineService.getAllFines()));
                case 2 -> ConsoleUI.runSafely(this::viewFinesByMember);
                case 3 -> ConsoleUI.runSafely(this::calculateAndAssessFine);
                case 4 -> ConsoleUI.runSafely(() -> showFines(fineService.getOutstandingFines()));
                case 5 -> ConsoleUI.runSafely(this::recordPayment);
                case 6 -> ConsoleUI.runSafely(this::viewFineById);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void viewFinesByMember() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Member ID: ");
        if (memberService.getMemberById(memberId).isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + memberId + ".");
            return;
        }
        List<Fine> fines = fineService.getFinesByMemberId(memberId);
        BigDecimal totalOutstanding = fineService.getTotalOutstandingFine(memberId);
        showFines(fines);
        ConsoleUI.showInfo("Total Outstanding Fine for Member " + memberId + ": Rs. " + totalOutstanding);
    }

    private void calculateAndAssessFine() throws SQLException {
        String loanId = ConsoleInput.getRequiredString("Loan ID: ");
        Optional<Loan> result = loanService.getLoanById(loanId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No loan found with ID " + loanId + ".");
            return;
        }

        Loan loan = result.get();
        long overdueDays = fineService.calculateOverdueDays(loan);
        BigDecimal amount = fineService.calculateFine(loan);

        ConsoleUI.displaySeparator();
        System.out.printf("Loan ID: %s | Member: %s%n",
                loan.getLoanId(), loan.getMember().getName());
        System.out.printf("Due Date: %s | Return Date: %s%n",
                loan.getDueDate(),
                loan.getReturnDate() != null ? loan.getReturnDate() : "Not returned");
        System.out.printf("Overdue Days: %d | Calculated Fine: Rs. %s%n", overdueDays, amount);
        ConsoleUI.displaySeparator();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            ConsoleUI.showInfo("No overdue fine applies to this loan.");
            return;
        }

        if (ConsoleInput.confirm("Create fine record for this loan?")) {
            String fineId = "FINE-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            fineService.createFine(fineId, loanId);
            ConsoleUI.showSuccess("Fine record created with ID " + fineId + ".");
        }
    }

    private void recordPayment() throws SQLException {
        String fineId = ConsoleInput.getRequiredString("Fine ID: ");
        Optional<Fine> result = fineService.getFineById(fineId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No fine found with ID " + fineId + ".");
            return;
        }

        Fine fine = result.get();
        ConsoleUI.displaySeparator();
        showFine(fine);

        BigDecimal remaining = fineService.getRemainingFineAmount(fine);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            ConsoleUI.showInfo("This fine has no remaining balance to pay (Status: " + fine.getStatus() + ").");
            return;
        }

        BigDecimal payment = ConsoleInput.getBigDecimal("Payment Amount (Remaining Rs. " + remaining + "): ");
        if (!ConsoleInput.confirm("Record payment of Rs. " + payment + " for fine " + fineId + "?")) {
            ConsoleUI.showInfo("Payment cancelled.");
            return;
        }

        if (fineService.payFine(fineId, payment)) {
            Optional<Fine> updated = fineService.getFineById(fineId);
            String statusText = updated.map(f -> f.getStatus().name()).orElse("UPDATED");
            ConsoleUI.showSuccess("Payment recorded. Current status: " + statusText + ".");
        } else {
            ConsoleUI.showError("Payment could not be recorded.");
        }
    }

    private void viewFineById() throws SQLException {
        String fineId = ConsoleInput.getRequiredString("Fine ID: ");
        Optional<Fine> result = fineService.getFineById(fineId);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No fine found with ID " + fineId + ".");
        } else {
            ConsoleUI.displaySeparator();
            showFine(result.get());
        }
    }

    private void showFines(List<Fine> fines) {
        if (fines.isEmpty()) {
            ConsoleUI.showInfo("No fines found.");
            return;
        }
        ConsoleUI.displaySeparator();
        fines.forEach(this::showFine);
    }

    private void showFine(Fine fine) {
        Loan loan = fine.getLoan();
        String memberLabel = (loan != null && loan.getMember() != null)
                ? loan.getMember().getName() + " (" + loan.getMember().getMemberId() + ")"
                : "(unknown)";
        BigDecimal remaining = fineService.getRemainingFineAmount(fine);
        String paidDate = fine.getPaidDate() != null ? fine.getPaidDate().toString() : "N/A";

        System.out.printf("Fine ID: %s | Loan ID: %s | Status: %s%n",
                fine.getFineId(), loan != null ? loan.getLoanId() : "-", fine.getStatus());
        System.out.printf("Member: %s%n", memberLabel);
        System.out.printf("Total: Rs. %s | Paid: Rs. %s | Remaining: Rs. %s%n",
                fine.getAmount(), fine.getPaidAmount(), remaining);
        System.out.printf("Assessed Date: %s | Paid Date: %s%n",
                fine.getAssessedDate(), paidDate);
        ConsoleUI.displaySeparator();
    }
}
