package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Reservation;
import com.library.notification.NotificationSender;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages member reservations for books.
 */
public class ReservationService {

    private final List<Reservation> reservations = new ArrayList<>();
    private final NotificationSender notificationSender;
    private int nextId = 1;

    public ReservationService(NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public Reservation reserveBook(Member member, Book book) {
        Reservation reservation = new Reservation(nextId++, book, member, LocalDate.now(), false);
        reservations.add(reservation);
        notificationSender.send(member, "Reservation placed for: " + book.getTitle());
        return reservation;
    }

    public void fulfillReservation(Reservation reservation) {
        reservation.setFulfilled(true);
        notificationSender.send(
                reservation.getMember(),
                "Reserved book is ready for pickup: " + reservation.getBook().getTitle());
    }

    public List<Reservation> getReservationsForMember(int memberId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getMember() != null && reservation.getMember().getId() == memberId) {
                result.add(reservation);
            }
        }
        return result;
    }
}
