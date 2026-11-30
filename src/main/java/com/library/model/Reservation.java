package com.library.model;

import java.time.LocalDate;

/**
 * Represents a member's reservation request for a book.
 */
public class Reservation {

    private int id;
    private Book book;
    private Member member;
    private LocalDate reservationDate;
    private boolean fulfilled;

    public Reservation() {
    }

    public Reservation(int id, Book book, Member member, LocalDate reservationDate, boolean fulfilled) {
        this.id = id;
        this.book = book;
        this.member = member;
        this.reservationDate = reservationDate;
        this.fulfilled = fulfilled;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public boolean isFulfilled() {
        return fulfilled;
    }

    public void setFulfilled(boolean fulfilled) {
        this.fulfilled = fulfilled;
    }
}
