package com.library.presentation.librarian;

import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.BookCopyService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian loan management operations. */
public class LoanManagementMenu {

    private final LoanService loanService;
    private final BookCopyService bookCopyService;
    private final MemberService memberService;

    public LoanManagementMenu(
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
            ConsoleUI.displayTitle("LOAN MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "View All Loans");
            ConsoleUI.displayMenuOption("2.", "Borrow a Book");
            ConsoleUI.displayMenuOption("3.", "Return a Book");
            ConsoleUI.displayMenuOption("4.", "Renew a Loan");
            ConsoleUI.displayMenuOption("5.", "View Active Loans");
            ConsoleUI.displayMenuOption("6.", "View Overdue Loans");
            ConsoleUI.displayMenuOption("7.", "Search Loans by Member");
            ConsoleUI.displayMenuOption("8.", "View Borrowing History / Loan Details");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(() -> showLoans(loanService.getAllLoans()));
                case 2 -> ConsoleUI.runSafely(this::borrowBook);
                case 3 -> ConsoleUI.runSafely(this::returnBook);
                case 4 -> ConsoleUI.runSafely(this::renewLoan);
                case 5 -> ConsoleUI.runSafely(() -> showLoans(loanService.getActiveLoans()));
                case 6 -> ConsoleUI.runSafely(this::viewOverdueLoans);
                case 7 -> ConsoleUI.runSafely(this::searchLoansByMember);
                case 8 -> ConsoleUI.runSafely(this::viewBorrowingHistory);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 8.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void borrowBook() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Member ID: ");
        if (memberService.getMemberById(memberId).isEmpty()) {
            ConsoleUI.showError("Member not found with ID " + memberId + ".");
            return;
        }

        String copyId = resolveCopyId();
        if (copyId == null) {
            return;
        }

        String loanId = "LOAN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        loanService.borrowBook(loanId, memberId, copyId);
        Optional<Loan> created = loanService.getLoanById(loanId);
        if (created.isPresent()) {
            ConsoleUI.showSuccess("Book borrowed. Loan ID: " + loanId
                    + " | Due Date: " + created.get().getDueDate());
        } else {
            ConsoleUI.showSuccess("Book borrowed. Loan ID: " + loanId + ".");
        }
    }

    private String resolveCopyId() throws SQLException {
        String directCopyId = ConsoleInput.getString("Book Copy ID (or press Enter to select by Book ID): ");
        if (!directCopyId.isBlank()) {
            return directCopyId;
        }

        String bookId = ConsoleInput.getRequiredString("Book ID: ");
        List<BookCopy> availableCopies = bookCopyService.getAvailableCopies(bookId);
        if (availableCopies.isEmpty()) {
            ConsoleUI.showError("No available copies found for book ID " + bookId + ".");
            return null;
        }

        ConsoleUI.showInfo("Available copies:");
        for (int i = 0; i < availableCopies.size(); i++) {
            BookCopy copy = availableCopies.get(i);
            System.out.printf("  %d. Copy ID: %s (%s)%n",
                    i + 1, copy.getCopyId(), copy.getBook().getTitle());
        }
        int selection = ConsoleInput.getInt("Select copy number (0 to cancel): ");
        if (selection == 0) {
            ConsoleUI.showInfo("Borrowing cancelled.");
            return null;
        }
        if (selection < 1 || selection > availableCopies.size()) {
            ConsoleUI.showError("Invalid copy selection.");
            return null;
        }
        return availableCopies.get(selection - 1).getCopyId();
    }

    private void returnBook() throws SQLException {
        String loanId = ConsoleInput.getRequiredString("Loan ID to return: ");
        Optional<Loan> loan = loanService.getLoanById(loanId);
        if (loan.isEmpty()) {
            ConsoleUI.showInfo("No loan found with ID " + loanId + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showLoan(loan.get());
        if (!ConsoleInput.confirm("Confirm return of this book?")) {
            ConsoleUI.showInfo("Return cancelled.");
            return;
        }

        if (loanService.returnBook(loanId)) {
            ConsoleUI.showSuccess("Book returned successfully.");
        } else {
            ConsoleUI.showError("Could not complete book return.");
        }
    }

    private void renewLoan() throws SQLException {
        String loanId = ConsoleInput.getRequiredString("Loan ID to renew: ");
        Optional<Loan> loan = loanService.getLoanById(loanId);
        if (loan.isEmpty()) {
            ConsoleUI.showInfo("No loan found with ID " + loanId + ".");
            return;
        }

        ConsoleUI.displaySeparator();
        showLoan(loan.get());
        if (loanService.renewLoan(loanId)) {
            Optional<Loan> updated = loanService.getLoanById(loanId);
            String newDue = updated.map(l -> l.getDueDate().toString()).orElse("updated");
            ConsoleUI.showSuccess("Loan renewed. New due date: " + newDue + ".");
        } else {
            ConsoleUI.showError("Loan could not be renewed.");
        }
    }

    private void viewOverdueLoans() throws SQLException {
        loanService.updateOverdueLoans();
        showLoans(loanService.getOverdueLoans());
    }

    private void searchLoansByMember() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Member ID: ");
        if (memberService.getMemberById(memberId).isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + memberId + ".");
            return;
        }
        showLoans(loanService.getLoansByMemberId(memberId));
    }

    private void viewBorrowingHistory() throws SQLException {
        ConsoleUI.displayMenuOption("1.", "Member Borrowing History");
        ConsoleUI.displayMenuOption("2.", "Single Loan by Loan ID");
        int option = ConsoleInput.getInt("Choose view (1 or 2): ");
        if (option == 1) {
            searchLoansByMember();
        } else if (option == 2) {
            String loanId = ConsoleInput.getRequiredString("Loan ID: ");
            Optional<Loan> loan = loanService.getLoanById(loanId);
            if (loan.isEmpty()) {
                ConsoleUI.showInfo("No loan found with ID " + loanId + ".");
            } else {
                ConsoleUI.displaySeparator();
                showLoan(loan.get());
            }
        } else {
            ConsoleUI.showError("Invalid option.");
        }
    }

    private void showLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            ConsoleUI.showInfo("No loans found.");
            return;
        }
        ConsoleUI.displaySeparator();
        loans.forEach(this::showLoan);
    }

    private void showLoan(Loan loan) {
        String memberLabel = loan.getMember() != null
                ? loan.getMember().getName() + " (" + loan.getMember().getMemberId() + ")"
                : "(unknown)";
        String bookTitle = (loan.getBookCopy() != null && loan.getBookCopy().getBook() != null)
                ? loan.getBookCopy().getBook().getTitle()
                : "(unknown)";
        String copyId = loan.getBookCopy() != null ? loan.getBookCopy().getCopyId() : "-";
        String returnDate = loan.getReturnDate() != null ? loan.getReturnDate().toString() : "Not returned";

        System.out.printf("Loan ID: %s | Status: %s%n", loan.getLoanId(), loan.getStatus());
        System.out.printf("Member: %s%n", memberLabel);
        System.out.printf("Book: %s | Copy ID: %s%n", bookTitle, copyId);
        System.out.printf("Borrowed: %s | Due: %s | Returned: %s%n",
                loan.getBorrowDate(), loan.getDueDate(), returnDate);
        ConsoleUI.displaySeparator();
    }
}
