package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a monetary fine assessed on an overdue loan.
 */
public class Fine {

    private int id;
    private Loan loan;
    private BigDecimal amount;
    private boolean paid;
    private LocalDate issuedDate;

    public Fine() {
    }

    public Fine(int id, Loan loan, BigDecimal amount, boolean paid, LocalDate issuedDate) {
        this.id = id;
        this.loan = loan;
        this.amount = amount;
        this.paid = paid;
        this.issuedDate = issuedDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Loan getLoan() {
        return loan;
    }

    public void setLoan(Loan loan) {
        this.loan = loan;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }
}
