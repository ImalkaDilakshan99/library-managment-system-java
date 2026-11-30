package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.LoanLimitExceededException;
import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.notification.NotificationSender;
import com.library.policy.LoanPolicy;
import com.library.repository.LoanRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * Coordinates borrowing and returning of book copies.
 */
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanPolicy loanPolicy;
    private final FineService fineService;
    private final NotificationSender notificationSender;

    public LoanService(
            LoanRepository loanRepository,
            LoanPolicy loanPolicy,
            FineService fineService,
            NotificationSender notificationSender) {
        this.loanRepository = loanRepository;
        this.loanPolicy = loanPolicy;
        this.fineService = fineService;
        this.notificationSender = notificationSender;
    }

    public Loan borrowBook(Member member, BookCopy copy) {
        if (copy == null || !copy.isAvailable()) {
            throw new BookNotAvailableException("Book copy is not available for loan.");
        }

        List<Loan> activeLoans = loanRepository.findActiveByMemberId(member.getId());
        if (!loanPolicy.canBorrow(member, activeLoans.size())) {
            throw new LoanLimitExceededException(
                    "Member has reached the loan limit or is inactive.");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(loanPolicy.getLoanPeriodDays());
        copy.setAvailable(false);

        Loan loan = new Loan(0, copy, member, today, dueDate);
        Loan saved = loanRepository.save(loan);
        notificationSender.send(member, "Book borrowed. Due date: " + dueDate);
        return saved;
    }

    public Loan returnBook(Loan loan) {
        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        if (loan.getBookCopy() != null) {
            loan.getBookCopy().setAvailable(true);
        }
        Loan saved = loanRepository.save(loan);
        fineService.assessFineIfOverdue(saved);
        return saved;
    }

    public List<Loan> getActiveLoansForMember(int memberId) {
        return loanRepository.findActiveByMemberId(memberId);
    }
}
