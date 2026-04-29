package com.lendit.p2.repository;

import com.lendit.p2.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserIdOrderByReservationDateTimeDesc(Long userId);
    List<Reservation> findByBookIdAndStatusOrderByReservationDateTimeAsc(Long bookId, Reservation.Status status);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservationDateTimeAsc(Long bookId, Reservation.Status status);
    boolean existsByUserIdAndBookIdAndStatusIn(Long userId, Long bookId, List<Reservation.Status> statuses);
}
