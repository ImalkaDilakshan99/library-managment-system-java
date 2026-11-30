package com.library.model;

import java.time.LocalDate;

/**
 * Represents a borrowing transaction of a book copy by a member.
 */
public class Loan {

    private int id;
    private BookCopy bookCopy;
    private Member member;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Loan() {
    }

    public Loan(int id, BookCopy bookCopy, Member member, LocalDate loanDate, LocalDate dueDate) {
        this.id = id;
        this.bookCopy = bookCopy;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public void setBookCopy(BookCopy bookCopy) {
        this.bookCopy = bookCopy;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue(LocalDate asOfDate) {
        LocalDate effectiveDate = returnDate != null ? returnDate : asOfDate;
        return dueDate != null && effectiveDate.isAfter(dueDate);
    }
}
