
package com.library.service;

import com.library.model.BookCopy;
import com.library.model.CopyStatus;
import com.library.model.Loan;
import com.library.model.LoanStatus;
import com.library.model.Member;

import com.library.repository.BookCopyRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * LoanService handles business logic related to book borrowing.
 *
 * Responsibilities:
 * - Borrow books
 * - Return books
 * - Renew loans
 * - Retrieve loan records
 * - Track member borrowing history
 * - Identify overdue loans
 * - Validate borrowing operations
 */
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;

    // Initial borrowing policy values.
    // These can later be moved into a configurable policy class.
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final int MAX_ACTIVE_LOANS = 5;

    // Constructor injection
    public LoanService(
            LoanRepository loanRepository,
            BookCopyRepository bookCopyRepository,
            MemberRepository memberRepository) {

        if (loanRepository == null ||
                bookCopyRepository == null ||
                memberRepository == null) {

            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.loanRepository = loanRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
    }

    /**
     * Borrow a book.
     */
    public void borrowBook(String loanId, String memberId, String copyId)
            throws SQLException {

        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID is required.");
        }

        validateId(memberId, "Member ID");
        validateId(copyId, "Copy ID");

        // Check whether loan ID already exists
        if (loanRepository.findLoanById(loanId).isPresent()) {
            throw new IllegalArgumentException(
                    "Loan ID already exists: " + loanId
            );
        }

        // Find member
        Member member = memberRepository.findMemberById(memberId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Member not found: " + memberId
                ));

        // Find physical book copy
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Book copy not found: " + copyId
                ));

        // Check copy availability
        if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This book copy is not available for borrowing."
            );
        }

        // Check member borrowing limit
        long activeLoanCount = loanRepository
                .findLoansByMemberId(memberId)
                .stream()
                .filter(loan ->
                        loan.getStatus() == LoanStatus.ACTIVE ||
                        loan.getStatus() == LoanStatus.OVERDUE
                )
                .count();

        if (activeLoanCount >= MAX_ACTIVE_LOANS) {
            throw new IllegalArgumentException(
                    "Member has reached the maximum borrowing limit of "
                            + MAX_ACTIVE_LOANS + " books."
            );
        }

        // Create loan dates
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(LOAN_PERIOD_DAYS);

        // Create loan record
        Loan loan = new Loan(
                loanId,
                member,
                copy,
                borrowDate,
                dueDate
        );

        // Update copy status
        copy.setStatus(CopyStatus.BORROWED);

        bookCopyRepository.updateBookCopy(copy);

        try {
            loanRepository.addLoan(loan);
        } catch (RuntimeException exception) {

            // Attempt to restore copy availability if loan insertion fails
            copy.setStatus(CopyStatus.AVAILABLE);
            bookCopyRepository.updateBookCopy(copy);

            throw exception;
        }
    }

    /**
     * Return a borrowed book.
     */
    public boolean returnBook(String loanId) throws SQLException {

        validateId(loanId, "Loan ID");

        Loan loan = loanRepository.findLoanById(loanId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found: " + loanId
                ));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalArgumentException(
                    "This book has already been returned."
            );
        }

        BookCopy copy = loan.getBookCopy();

        // Change copy status
        copy.setStatus(CopyStatus.AVAILABLE);

        bookCopyRepository.updateBookCopy(copy);

        try {
            // Update loan information
            loan.setReturnDate(LocalDate.now());
            loan.setStatus(LoanStatus.RETURNED);

            return loanRepository.updateLoan(loan);

        } catch (RuntimeException exception) {

            // Attempt to restore previous copy status
            copy.setStatus(CopyStatus.BORROWED);
            bookCopyRepository.updateBookCopy(copy);

            throw exception;
        }
    }

    /**
     * Renew an active loan.
     */
    public boolean renewLoan(String loanId) throws SQLException {

        validateId(loanId, "Loan ID");

        Loan loan = loanRepository.findLoanById(loanId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found: " + loanId
                ));

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Only active loans can be renewed."
            );
        }

        // Extend due date by the standard loan period
        LocalDate newDueDate =
                loan.getDueDate().plusDays(LOAN_PERIOD_DAYS);

        loan.setDueDate(newDueDate);

        return loanRepository.updateLoan(loan);
    }

    /**
     * Find loan by ID.
     */
    public Optional<Loan> getLoanById(String loanId)
            throws SQLException {

        validateId(loanId, "Loan ID");

        return loanRepository.findLoanById(loanId);
    }

    /**
     * Retrieve all loan records.
     */
    public List<Loan> getAllLoans() throws SQLException {

        return loanRepository.findAllLoans();
    }

    /**
     * Retrieve all loans belonging to a member.
     */
    public List<Loan> getLoansByMemberId(String memberId)
            throws SQLException {

        validateId(memberId, "Member ID");

        return loanRepository.findLoansByMemberId(memberId);
    }

    /**
     * Retrieve currently active loans.
     */
    public List<Loan> getActiveLoans() throws SQLException {

        return loanRepository.findActiveLoans();
    }

    /**
     * Retrieve overdue loans.
     */
    public List<Loan> getOverdueLoans() throws SQLException {

        return loanRepository.findAllLoans()
                .stream()
                .filter(loan ->
                        loan.getStatus() == LoanStatus.OVERDUE
                )
                .collect(Collectors.toList());
    }

    /**
     * Update active loans that have passed their due dates.
     */
    public void updateOverdueLoans() throws SQLException {

        List<Loan> activeLoans = loanRepository.findActiveLoans();

        LocalDate today = LocalDate.now();

        for (Loan loan : activeLoans) {

            if (loan.getStatus() == LoanStatus.ACTIVE &&
                    loan.getDueDate().isBefore(today)) {

                loan.setStatus(LoanStatus.OVERDUE);

                loanRepository.updateLoan(loan);
            }
        }
    }

    /**
     * Check whether a member has active or overdue loans.
     */
    public boolean hasOutstandingLoans(String memberId)
            throws SQLException {

        validateId(memberId, "Member ID");

        return loanRepository.findLoansByMemberId(memberId)
                .stream()
                .anyMatch(loan ->
                        loan.getStatus() == LoanStatus.ACTIVE ||
                        loan.getStatus() == LoanStatus.OVERDUE
                );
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
