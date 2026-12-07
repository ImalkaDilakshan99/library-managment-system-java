package com.library.presentation.member;

import com.library.model.Loan;
import com.library.model.LoanStatus;
import com.library.model.Member;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.FineService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Console presentation for member profile viewing, updating, and borrowing summary. */
public class MemberProfileMenu {

    private final MemberService memberService;
    private final LoanService loanService;
    private final FineService fineService;

    public MemberProfileMenu(
            MemberService memberService,
            LoanService loanService,
            FineService fineService) {
        if (memberService == null || loanService == null || fineService == null) {
            throw new IllegalArgumentException("MemberService, LoanService, and FineService are required.");
        }
        this.memberService = memberService;
        this.loanService = loanService;
        this.fineService = fineService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("MEMBER PROFILE");
            ConsoleUI.displayMenuOption("1.", "View Profile");
            ConsoleUI.displayMenuOption("2.", "Update Personal Information");
            ConsoleUI.displayMenuOption("3.", "View Borrowing Summary");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::viewProfile);
                case 2 -> ConsoleUI.runSafely(this::updateProfile);
                case 3 -> ConsoleUI.runSafely(this::viewBorrowingSummary);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 3.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void viewProfile() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }
        ConsoleUI.displaySeparator();
        showMember(member);
    }

    private void updateProfile() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }

        ConsoleUI.displaySeparator();
        showMember(member);
        ConsoleUI.showInfo("Press Enter to keep an existing value.");

        String nameInput = ConsoleInput.getString("Name [" + member.getName() + "]: ");
        String emailInput = ConsoleInput.getString("Email [" + member.getEmail() + "]: ");
        String currentPhone = member.getPhone() == null ? "" : member.getPhone();
        String phoneInput = ConsoleInput.getString("Phone [" + currentPhone + "]: ");
        String currentAddress = member.getAddress() == null ? "" : member.getAddress();
        String addressInput = ConsoleInput.getString("Address [" + currentAddress + "]: ");

        if (!nameInput.isBlank()) {
            member.setName(nameInput);
        }
        if (!emailInput.isBlank()) {
            member.setEmail(emailInput);
        }
        if (!phoneInput.isBlank()) {
            member.setPhone(phoneInput);
        }
        if (!addressInput.isBlank()) {
            member.setAddress(addressInput);
        }

        if (memberService.updateMember(member)) {
            ConsoleUI.showSuccess("Personal information updated.");
        } else {
            ConsoleUI.showError("Personal information could not be updated.");
        }
    }

    private void viewBorrowingSummary() throws SQLException {
        Member member = promptAndValidateMember();
        if (member == null) {
            return;
        }

        loanService.updateOverdueLoans();
        List<Loan> loans = loanService.getLoansByMemberId(member.getMemberId());
        long activeCount = loans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
        long overdueCount = loans.stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).count();
        long returnedCount = loans.stream().filter(l -> l.getStatus() == LoanStatus.RETURNED).count();
        BigDecimal outstandingFine = fineService.getTotalOutstandingFine(member.getMemberId());

        ConsoleUI.displaySeparator();
        ConsoleUI.displayWelcome(member.getName());
        System.out.printf("Member ID         : %s%n", member.getMemberId());
        System.out.printf("Total Loans       : %d%n", loans.size());
        System.out.printf("Active Loans      : %d%n", activeCount);
        System.out.printf("Overdue Loans     : %d%n", overdueCount);
        System.out.printf("Returned Loans    : %d%n", returnedCount);
        System.out.printf("Outstanding Fines : Rs. %s%n", outstandingFine);
        ConsoleUI.displaySeparator();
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

    private void showMember(Member member) {
        System.out.printf("Member ID  : %s%n", member.getMemberId());
        System.out.printf("Name       : %s%n", member.getName());
        System.out.printf("Email      : %s%n", member.getEmail());
        System.out.printf("Phone      : %s%n",
                (member.getPhone() == null || member.getPhone().isBlank()) ? "(none)" : member.getPhone());
        System.out.printf("Address    : %s%n",
                (member.getAddress() == null || member.getAddress().isBlank()) ? "(none)" : member.getAddress());
        System.out.printf("Registered : %s%n", member.getRegisteredDate());
        ConsoleUI.displaySeparator();
    }
}
