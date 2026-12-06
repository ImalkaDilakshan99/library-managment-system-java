
package com.library.service;

import com.library.model.Fine;
import com.library.model.Loan;
import com.library.model.FineStatus;

import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * FineService handles business logic related to library fines.
 *
 * Responsibilities:
 * - Calculate overdue fines
 * - Create fine records
 * - Retrieve fines
 * - Record fine payments
 * - Retrieve outstanding fines
 * - Track member fine history
 */
public class FineService {

    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;

    // Initial fine rate: Rs. 10 per overdue day
    private static final BigDecimal FINE_RATE =
            new BigDecimal("10.00");

    // Constructor injection
    public FineService(
            FineRepository fineRepository,
            LoanRepository loanRepository) {

        if (fineRepository == null || loanRepository == null) {
            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;
    }

    /**
     * Calculate the overdue days for a loan.
     */
    public long calculateOverdueDays(Loan loan) {

        if (loan == null) {
            throw new IllegalArgumentException(
                    "Loan cannot be null."
            );
        }

        LocalDate dueDate = loan.getDueDate();

        LocalDate endDate = loan.getReturnDate() != null
                ? loan.getReturnDate()
                : LocalDate.now();

        if (!endDate.isAfter(dueDate)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(dueDate, endDate);
    }

    /**
     * Calculate the fine amount for a loan.
     */
    public BigDecimal calculateFine(Loan loan) {

        long overdueDays = calculateOverdueDays(loan);

        return FINE_RATE
                .multiply(BigDecimal.valueOf(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Create a fine record for an overdue loan.
     */
    public void createFine(String fineId, String loanId)
            throws SQLException {

        validateId(fineId, "Fine ID");
        validateId(loanId, "Loan ID");

        // Check duplicate fine ID
        if (fineRepository.findFineById(fineId).isPresent()) {
            throw new IllegalArgumentException(
                    "Fine already exists with ID: " + fineId
            );
        }

        // Find loan
        Loan loan = loanRepository.findLoanById(loanId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found: " + loanId
                ));

        // Calculate overdue amount
        BigDecimal amount = calculateFine(loan);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "This loan does not have an overdue fine."
            );
        }

        // Prevent multiple fine records for one loan
        if (fineRepository.findByLoanId(loanId).isPresent()) {
            throw new IllegalArgumentException(
                    "A fine record already exists for this loan."
            );
        }

        Fine fine = new Fine(
                fineId,
                loan,
                amount,
                BigDecimal.ZERO,
                FineStatus.UNPAID
        );

        fineRepository.addFine(fine);
    }

    /**
     * Retrieve a fine using its ID.
     */
    public Optional<Fine> getFineById(String fineId)
            throws SQLException {

        validateId(fineId, "Fine ID");

        return fineRepository.findFineById(fineId);
    }

    /**
     * Retrieve all fine records.
     */
    public List<Fine> getAllFines() throws SQLException {

        return fineRepository.findAllFines();
    }

    /**
     * Retrieve fines belonging to a member.
     */
    public List<Fine> getFinesByMemberId(String memberId)
            throws SQLException {

        validateId(memberId, "Member ID");

        return fineRepository.findByMemberId(memberId);
    }

    /**
     * Retrieve all outstanding fines.
     */
    public List<Fine> getOutstandingFines() throws SQLException {

        return fineRepository.findAllFines()
                .stream()
                .filter(fine ->
                        fine.getStatus() == FineStatus.UNPAID ||
                                fine.getStatus() == FineStatus.PARTIALLY_PAID
                )
                .toList();
    }

    /**
     * Record a payment towards a fine.
     */
    public boolean payFine(String fineId, BigDecimal paymentAmount)
            throws SQLException {

        validateId(fineId, "Fine ID");

        if (paymentAmount == null ||
                paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        Fine fine = fineRepository.findFineById(fineId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fine not found: " + fineId
                ));

        if (fine.getStatus() == FineStatus.PAID ||
                fine.getStatus() == FineStatus.WAIVED) {
            throw new IllegalArgumentException(
                    "This fine cannot accept payments."
            );
        }

        BigDecimal remainingAmount =
                fine.getAmount().subtract(fine.getPaidAmount());

        if (paymentAmount.compareTo(remainingAmount) > 0) {
            throw new IllegalArgumentException(
                    "Payment exceeds the outstanding fine amount."
            );
        }

        BigDecimal newPaidAmount =
                fine.getPaidAmount().add(paymentAmount);

        fine.setPaidAmount(newPaidAmount);

        if (newPaidAmount.compareTo(fine.getAmount()) >= 0) {
            fine.setStatus(FineStatus.PAID);
            fine.setPaidDate(LocalDate.now());
        } else {
            fine.setStatus(FineStatus.PARTIALLY_PAID);
            fine.setPaidDate(null);
        }

        return fineRepository.updateFine(fine);
    }

    /**
     * Calculate the remaining amount of a fine.
     */
    public BigDecimal getRemainingFineAmount(Fine fine) {

        if (fine == null) {
            throw new IllegalArgumentException(
                    "Fine cannot be null."
            );
        }

        if (fine.getStatus() == FineStatus.PAID ||
                fine.getStatus() == FineStatus.WAIVED) {
            return BigDecimal.ZERO;
        }

        return fine.getAmount()
                .subtract(fine.getPaidAmount())
                .max(BigDecimal.ZERO);
    }

    /**
     * Get the total outstanding fines for a member.
     */
    public BigDecimal getTotalOutstandingFine(String memberId)
            throws SQLException {

        validateId(memberId, "Member ID");

        return fineRepository.findByMemberId(memberId)
                .stream()
                .map(this::getRemainingFineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
