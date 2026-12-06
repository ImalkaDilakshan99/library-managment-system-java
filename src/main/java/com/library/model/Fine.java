
package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Fine {

    private String fineId;
    private Loan loan;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private LocalDate assessedDate;
    private LocalDate paidDate;
    private FineStatus status;

    public Fine(
            String fineId,
            Loan loan,
            BigDecimal amount,
            BigDecimal paidAmount,
            FineStatus status) {

        this(fineId, loan, amount, paidAmount, LocalDate.now(), null, status);
    }

    public Fine(
            String fineId,
            Loan loan,
            BigDecimal amount,
            LocalDate assessedDate) {

        this(
                fineId,
                loan,
                amount,
                BigDecimal.ZERO,
                assessedDate,
                null,
                FineStatus.UNPAID
        );
    }

    public Fine(
            String fineId,
            Loan loan,
            BigDecimal amount,
            BigDecimal paidAmount,
            LocalDate assessedDate,
            LocalDate paidDate,
            FineStatus status) {

        this.fineId = fineId;
        this.loan = loan;
        this.amount = amount;
        this.paidAmount = paidAmount;
        this.assessedDate = assessedDate;
        this.paidDate = paidDate;
        this.status = status;
    }

    public String getFineId() {
        return fineId;
    }

    public Loan getLoan() {
        return loan;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public LocalDate getAssessedDate() {
        return assessedDate;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public FineStatus getStatus() {
        return status;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }

    public void setStatus(FineStatus status) {
        this.status = status;
    }
}
