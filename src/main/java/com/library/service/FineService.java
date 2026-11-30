package com.library.service;

import com.library.model.Fine;
import com.library.model.Loan;
import com.library.notification.NotificationSender;
import com.library.policy.FinePolicy;
import com.library.repository.FineRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Handles overdue fine assessment and payment tracking.
 */
public class FineService {

    private final FineRepository fineRepository;
    private final FinePolicy finePolicy;
    private final NotificationSender notificationSender;

    public FineService(
            FineRepository fineRepository,
            FinePolicy finePolicy,
            NotificationSender notificationSender) {
        this.fineRepository = fineRepository;
        this.finePolicy = finePolicy;
        this.notificationSender = notificationSender;
    }

    public Optional<Fine> assessFineIfOverdue(Loan loan) {
        LocalDate effectiveReturn = loan.getReturnDate() != null ? loan.getReturnDate() : LocalDate.now();
        if (loan.getDueDate() == null || !effectiveReturn.isAfter(loan.getDueDate())) {
            return Optional.empty();
        }

        long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), effectiveReturn);
        BigDecimal amount = finePolicy.calculateFine(overdueDays);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        Fine fine = new Fine(0, loan, amount, false, LocalDate.now());
        Fine saved = fineRepository.save(fine);
        notificationSender.send(loan.getMember(), "Overdue fine issued: " + amount);
        return Optional.of(saved);
    }

    public Fine markAsPaid(Fine fine) {
        fine.setPaid(true);
        return fineRepository.save(fine);
    }

    public List<Fine> getUnpaidFinesForMember(int memberId) {
        return fineRepository.findUnpaidByMemberId(memberId);
    }
}
