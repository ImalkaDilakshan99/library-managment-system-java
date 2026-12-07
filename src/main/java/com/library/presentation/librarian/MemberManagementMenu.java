package com.library.presentation.librarian;

import com.library.model.Member;
import com.library.presentation.util.ConsoleInput;
import com.library.presentation.util.ConsoleUI;
import com.library.service.LoanService;
import com.library.service.MemberService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Console presentation for librarian member management operations. */
public class MemberManagementMenu {

    private final MemberService memberService;
    private final LoanService loanService;

    public MemberManagementMenu(MemberService memberService, LoanService loanService) {
        if (memberService == null || loanService == null) {
            throw new IllegalArgumentException("MemberService and LoanService are required.");
        }
        this.memberService = memberService;
        this.loanService = loanService;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.displayTitle("MEMBER MANAGEMENT");
            ConsoleUI.displayMenuOption("1.", "Register Member");
            ConsoleUI.displayMenuOption("2.", "View All Members");
            ConsoleUI.displayMenuOption("3.", "Search Members");
            ConsoleUI.displayMenuOption("4.", "View Member Details");
            ConsoleUI.displayMenuOption("5.", "Update Member Details");
            ConsoleUI.displayMenuOption("6.", "Remove Member");
            ConsoleUI.displayMenuOption("0.", "Back");
            ConsoleUI.displaySeparator();

            switch (ConsoleInput.getInt("Select an option: ")) {
                case 1 -> ConsoleUI.runSafely(this::registerMember);
                case 2 -> ConsoleUI.runSafely(() -> showMembers(memberService.getAllMembers()));
                case 3 -> ConsoleUI.runSafely(this::searchMembers);
                case 4 -> ConsoleUI.runSafely(this::viewMemberDetails);
                case 5 -> ConsoleUI.runSafely(this::updateMemberDetails);
                case 6 -> ConsoleUI.runSafely(this::removeMember);
                case 0 -> running = false;
                default -> ConsoleUI.showError("Invalid option. Choose 0 through 6.");
            }
            if (running) {
                ConsoleInput.pause();
            }
        }
    }

    private void registerMember() throws SQLException {
        String name = ConsoleInput.getRequiredString("Full Name: ");
        String email = ConsoleInput.getRequiredString("Email: ");
        String phone = ConsoleInput.getString("Phone (optional): ");
        String address = ConsoleInput.getString("Address (optional): ");
        String id = "MEM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        Member member = new Member(id, name, email, phone, address, LocalDate.now());
        memberService.addMember(member);
        ConsoleUI.showSuccess("Member registered with ID " + id + ".");
    }

    private void searchMembers() throws SQLException {
        String keyword = ConsoleInput.getRequiredString("Search name, email, or phone: ");
        showMembers(memberService.searchMembers(keyword));
    }

    private void viewMemberDetails() throws SQLException {
        String id = ConsoleInput.getRequiredString("Member ID: ");
        Optional<Member> result = memberService.getMemberById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + id + ".");
        } else {
            ConsoleUI.displaySeparator();
            showMember(result.get());
        }
    }

    private void updateMemberDetails() throws SQLException {
        String id = ConsoleInput.getRequiredString("Member ID to update: ");
        Optional<Member> result = memberService.getMemberById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + id + ".");
            return;
        }

        Member member = result.get();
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
            ConsoleUI.showSuccess("Member details updated.");
        } else {
            ConsoleUI.showError("Member details could not be updated.");
        }
    }

    private void removeMember() throws SQLException {
        String id = ConsoleInput.getRequiredString("Member ID to remove: ");
        Optional<Member> result = memberService.getMemberById(id);
        if (result.isEmpty()) {
            ConsoleUI.showInfo("No member found with ID " + id + ".");
            return;
        }

        if (loanService.hasOutstandingLoans(id)) {
            ConsoleUI.showError("This member cannot be removed while they have active or overdue loans.");
            return;
        }

        ConsoleUI.displaySeparator();
        showMember(result.get());
        if (!ConsoleInput.confirm("Remove this member?")) {
            ConsoleUI.showInfo("Removal cancelled.");
            return;
        }

        if (memberService.deleteMember(id)) {
            ConsoleUI.showSuccess("Member removed.");
        } else {
            ConsoleUI.showError("Member could not be removed.");
        }
    }

    private void showMembers(List<Member> members) {
        if (members.isEmpty()) {
            ConsoleUI.showInfo("No members found.");
            return;
        }
        ConsoleUI.displaySeparator();
        members.forEach(this::showMember);
    }

    private void showMember(Member member) {
        System.out.printf("ID: %s | Name: %s | Registered: %s%n",
                member.getMemberId(), member.getName(), member.getRegisteredDate());
        System.out.printf("Email: %s | Phone: %s%n",
                member.getEmail(),
                (member.getPhone() == null || member.getPhone().isBlank()) ? "(none)" : member.getPhone());
        System.out.printf("Address: %s%n",
                (member.getAddress() == null || member.getAddress().isBlank()) ? "(none)" : member.getAddress());
        ConsoleUI.displaySeparator();
    }
}
