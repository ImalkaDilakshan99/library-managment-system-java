
package com.library.presentation;

import com.library.model.Fine;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.presentation.member.MemberBookMenu;
import com.library.presentation.member.MemberLoanMenu;
import com.library.presentation.member.MemberProfileMenu;
import com.library.presentation.member.MemberReservationMenu;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.FineService;
import com.library.service.MemberService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MemberMenu {

    private final MemberBookMenu memberBookMenu;
    private final MemberLoanMenu memberLoanMenu;
    private final MemberReservationMenu memberReservationMenu;
    private final MemberProfileMenu memberProfileMenu;
    private final FineService fineService;
    private final MemberService memberService;

    public MemberMenu(
            MemberBookMenu memberBookMenu,
            MemberLoanMenu memberLoanMenu,
            MemberReservationMenu memberReservationMenu,
            MemberProfileMenu memberProfileMenu,
            FineService fineService,
            MemberService memberService) {
        if (memberBookMenu == null
                || memberLoanMenu == null
                || memberReservationMenu == null
                || memberProfileMenu == null
                || fineService == null
                || memberService == null) {
            throw new IllegalArgumentException("All member submenus and required services must not be null.");
        }
        this.memberBookMenu = memberBookMenu;
        this.memberLoanMenu = memberLoanMenu;
        this.memberReservationMenu = memberReservationMenu;
        this.memberProfileMenu = memberProfileMenu;
        this.fineService = fineService;
        this.memberService = memberService;
    }

    public void display() {

        boolean running = true;

        while (running) {

            ConsoleUI.displayTitle("MEMBER MENU");

            ConsoleUI.displayMenuOption("1.", "Search Books");
            ConsoleUI.displayMenuOption("2.", "View Available Books");
            ConsoleUI.displayMenuOption("3.", "Borrow Book");
            ConsoleUI.displayMenuOption("4.", "Return Book");
            ConsoleUI.displayMenuOption("5.", "Renew Loan");
            ConsoleUI.displayMenuOption("6.", "Reserve Book");
            ConsoleUI.displayMenuOption("7.", "View Borrowing History");
            ConsoleUI.displayMenuOption("8.", "View Fines");
            ConsoleUI.displayMenuOption("9.", "Member Profile");
            ConsoleUI.displayMenuOption("0.", "Back to Main Menu");

            ConsoleUI.displaySeparator();

            int choice = ConsoleInput.getInt("Select an option: ");
            boolean shouldPause = true;

            switch (choice) {
                case 1:
                    memberBookMenu.displaySearchMenu();
                    shouldPause = false;
                    break;
                case 2:
                    memberBookMenu.viewAvailableBooks();
                    break;
                case 3:
                    memberLoanMenu.borrowBook();
                    break;
                case 4:
                    memberLoanMenu.returnBook();
                    break;
                case 5:
                    memberLoanMenu.renewLoan();
                    break;
                case 6:
                    memberReservationMenu.display();
                    shouldPause = false;
                    break;
                case 7:
                    memberLoanMenu.display();
                    shouldPause = false;
                    break;
                case 8:
                    ConsoleUI.runSafely(this::viewMemberFines);
                    break;
                case 9:
                    memberProfileMenu.display();
                    shouldPause = false;
                    break;
                case 0:
                    running = false;
                    shouldPause = false;
                    break;
                default:
                    ConsoleUI.showError("Invalid option! Choose 0 through 9.");
            }

            if (running && shouldPause) {
                ConsoleInput.pause();
            }
        }
    }

    private void viewMemberFines() throws SQLException {
        String memberId = ConsoleInput.getRequiredString("Enter your Member ID: ");
        Optional<Member> member = memberService.getMemberById(memberId);
        if (member.isEmpty()) {
            ConsoleUI.showError("Member not found with ID " + memberId + ".");
            return;
        }

        List<Fine> fines = fineService.getFinesByMemberId(memberId);
        BigDecimal totalOutstanding = fineService.getTotalOutstandingFine(memberId);

        if (fines.isEmpty()) {
            ConsoleUI.showInfo("You have no fine records.");
            return;
        }

        ConsoleUI.displaySeparator();
        for (Fine fine : fines) {
            Loan loan = fine.getLoan();
            BigDecimal remaining = fineService.getRemainingFineAmount(fine);
            String paidDate = fine.getPaidDate() != null ? fine.getPaidDate().toString() : "N/A";
            System.out.printf("Fine ID: %s | Loan ID: %s | Status: %s%n",
                    fine.getFineId(), loan != null ? loan.getLoanId() : "-", fine.getStatus());
            System.out.printf("Amount: Rs. %s | Paid: Rs. %s | Remaining: Rs. %s%n",
                    fine.getAmount(), fine.getPaidAmount(), remaining);
            System.out.printf("Assessed: %s | Paid Date: %s%n",
                    fine.getAssessedDate(), paidDate);
            ConsoleUI.displaySeparator();
        }
        ConsoleUI.showInfo("Total Outstanding Fine: Rs. " + totalOutstanding);
    }
}
