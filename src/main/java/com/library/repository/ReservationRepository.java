
package com.library.repository;

import com.library.model.Reservation;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    boolean addReservation(Reservation reservation);

    boolean updateReservation(Reservation reservation);

    boolean deleteReservation(String reservationId);

    Optional<Reservation> findReservationById(String reservationId);

    List<Reservation> findAllReservations();

    List<Reservation> findReservationsByMemberId(String memberId);

}
