
package com.library.model;

import java.time.LocalDate;

public class Reservation {

    private String reservationId;
    private Member member;
    private Book book;
    private LocalDate reservationDate;
    private LocalDate expiryDate;
    private ReservationStatus status;

    public Reservation(
            String reservationId,
            Member member,
            Book book,
            LocalDate reservationDate) {

        this.reservationId = reservationId;
        this.member = member;
        this.book = book;
        this.reservationDate = reservationDate;
        this.expiryDate = null;
        this.status = ReservationStatus.WAITING;
    }

    public String getReservationId() {
        return reservationId;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
