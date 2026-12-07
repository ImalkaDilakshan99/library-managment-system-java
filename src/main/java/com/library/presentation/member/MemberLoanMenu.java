package com.library.presentation.member;

import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.model.LoanStatus;
import com.library.model.Member;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.BookCopyService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for member borrowing, returning, renewing, and loan history. */
public class MemberLoanMenu {

    private final LoanService loanService;
    private final BookCopyService bookCopyService;
    private final MemberService memberService;

    public MemberLoanMenu(
            LoanService loanService,
            BookCopyService bookCopyService,
            MemberService memberService) {
        if (loanService == null || bookCopyService == null || memberService == null) {
            throw new IllegalArgumentException("LoanService, BookCopyService, and MemberService are required.");
        }
        this.loanService = loanService;
        this.bookCopyService = bookCopyService;
        this.memberService = memberService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("MEMBER LOANS & HISTORY");
            ConsoleUI.displayMenuOption("1.", "Borrow a Book");
            ConsoleUI.displayMenuOption("2.", "Return a Book");
            ConsoleUI.displayMenuOption("3.", "Renew a Loan");
            ConsoleUI.displayMenuOption("4.", "View Active Loans");
            ConsoleUI.displayMenuOption("5.", "View Borrowing History");
            ConsoleUI.displayMenuOption("6.", "View Overdue Loans");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> borrowBook();
                case 2 -> returnBook();
                case 3 -> renewLoan();
                case 4 -> viewActiveLoans();
                case 5 -> viewBorrowingHistory();
                case 6 -> viewOverdueLoans();
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    public void borrowBook() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }

            String copyId = resolveCopyId();
            if (copyId == null) {
                return;
            }

            String loanId = "LOAN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            loanService.borrowBook(loanId, member.getMemberId(), copyId);
            Optional<Loan> created = loanService.getLoanById(loanId);
            if (created.isPresent()) {
                ConsoleUI.showSuccess("Book borrowed successfully. Loan ID: " + loanId
                        + " | Due Date: " + created.get().getDueDate());
            } else {
                ConsoleUI.showSuccess("Book borrowed successfully. Loan ID: " + loanId + ".");
            }
        });
    }

    public void returnBook() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }

            List<Loan> activeLoans = loanService.getLoansByMemberId(member.getMemberId()).stream()
                    .filter(l -> l.getStatus() == LoanStatus.ACTIVE || l.getStatus() == LoanStatus.OVERDUE)
                    .toList();
            if (activeLoans.isEmpty()) {
                ConsoleUI.showInfo("You have no active loans to return.");
                return;
            }

            showLoans(activeLoans);
            String loanId = ConsoleInput.getRequiredString("Enter Loan ID to return: ");
            Optional<Loan> target = loanService.getLoanById(loanId);
            if (target.isEmpty() || !target.get().getMember().getMemberId().equals(member.getMemberId())) {
                ConsoleUI.showError("No matching loan found for member " + member.getMemberId() + ".");
                return;
            }

            if (!ConsoleInput.confirm("Confirm returning \"" + target.get().getBookCopy().getBook().getTitle() + "\"?")) {
                ConsoleUI.showInfo("Return cancelled.");
                return;
            }

            if (loanService.returnBook(loanId)) {
                ConsoleUI.showSuccess("Book returned successfully.");
            } else {
                ConsoleUI.showError("Book could not be returned.");
            }
        });
    }

    public void renewLoan() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }

            List<Loan> activeLoans = loanService.getLoansByMemberId(member.getMemberId()).stream()
                    .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                    .toList();
            if (activeLoans.isEmpty()) {
                ConsoleUI.showInfo("You have no active loans eligible for renewal.");
                return;
            }

            showLoans(activeLoans);
            String loanId = ConsoleInput.getRequiredString("Enter Loan ID to renew: ");
            Optional<Loan> target = loanService.getLoanById(loanId);
            if (target.isEmpty() || !target.get().getMember().getMemberId().equals(member.getMemberId())) {
                ConsoleUI.showError("No matching loan found for member " + member.getMemberId() + ".");
                return;
            }

            if (loanService.renewLoan(loanId)) {
                Optional<Loan> updated = loanService.getLoanById(loanId);
                String due = updated.map(l -> l.getDueDate().toString()).orElse("updated");
                ConsoleUI.showSuccess("Loan renewed. New due date: " + due + ".");
            } else {
                ConsoleUI.showError("Loan could not be renewed.");
            }
        });
    }

    public void viewActiveLoans() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }
            List<Loan> active = loanService.getLoansByMemberId(member.getMemberId()).stream()
                    .filter(l -> l.getStatus() == LoanStatus.ACTIVE || l.getStatus() == LoanStatus.OVERDUE)
                    .toList();
            showLoans(active);
        });
    }

    public void viewBorrowingHistory() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }
            showLoans(loanService.getLoansByMemberId(member.getMemberId()));
        });
    }

    public void viewOverdueLoans() {
        ConsoleUI.runSafely(() -> {
            Member member = promptAndValidateMember();
            if (member == null) {
                return;
            }
            loanService.updateOverdueLoans();
            List<Loan> overdue = loanService.getLoansByMemberId(member.getMemberId()).stream()
                    .filter(l -> l.getStatus() == LoanStatus.OVERDUE)
                    .toList();
            showLoans(overdue);
        });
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

    private String resolveCopyId() throws SQLException {
        String directCopyId = ConsoleInput.getString("Book Copy ID (or press Enter to choose by Book ID): ");
        if (!directCopyId.isBlank()) {
            return directCopyId;
        }

        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        List<BookCopy> available = bookCopyService.getAvailableCopies(bookId);
        if (available.isEmpty()) {
            ConsoleUI.showError("No available copies found for book ID " + bookId + ".");
            return null;
        }

        ConsoleUI.showInfo("Available copies:");
        for (int i = 0; i < available.size(); i++) {
            BookCopy copy = available.get(i);
            System.out.printf("  %d. Copy ID: %s (%s)%n",
                    i + 1, copy.getCopyId(), copy.getBook().getTitle());
        }
        int selection = ConsoleInput.getInt("Select copy number (0 to cancel): ");
        if (selection == 0) {
            ConsoleUI.showInfo("Borrowing cancelled.");
            return null;
        }
        if (selection < 1 || selection > available.size()) {
            ConsoleUI.showError("Invalid copy selection.");
            return null;
        }
        return available.get(selection - 1).getCopyId();
    }

    private void showLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            ConsoleUI.showInfo("No loan records found.");
            return;
        }
        ConsoleUI.displaySeparator();
        for (Loan loan : loans) {
            String title = (loan.getBookCopy() != null && loan.getBookCopy().getBook() != null)
                    ? loan.getBookCopy().getBook().getTitle()
                    : "(unknown)";
            String copyId = loan.getBookCopy() != null ? loan.getBookCopy().getCopyId() : "-";
            String returnDate = loan.getReturnDate() != null ? loan.getReturnDate().toString() : "Not returned";

            System.out.printf("Loan ID: %s | Status: %s%n", loan.getLoanId(), loan.getStatus());
            System.out.printf("Book: %s | Copy ID: %s%n", title, copyId);
            System.out.printf("Borrowed: %s | Due: %s | Returned: %s%n",
                    loan.getBorrowDate(), loan.getDueDate(), returnDate);
            ConsoleUI.displaySeparator();
        }
    }
}
