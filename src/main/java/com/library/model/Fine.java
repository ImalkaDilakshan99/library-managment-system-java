
package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Fine {

    private String fineId;
    private Loan loan;
    private BigDecimal amount;
    private LocalDate assessedDate;
    private LocalDate paidDate;
    private FineStatus status;

    public Fine(
            String fineId,
            Loan loan,
            BigDecimal amount,
            LocalDate assessedDate) {

        this.fineId = fineId;
        this.loan = loan;
        this.amount = amount;
        this.assessedDate = assessedDate;
        this.paidDate = null;
        this.status = FineStatus.UNPAID;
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

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }

    public void setStatus(FineStatus status) {
        this.status = status;
    }
}
