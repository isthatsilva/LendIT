package com.lendit.p2.dto;

import com.lendit.p2.model.Reservation;

import java.time.LocalDateTime;

public record ReservationDto(Long id, Long bookId, String bookTitle, String bookAuthor,
                             LocalDateTime reservationDateTime, LocalDateTime expiresAt, String status) {
    public static ReservationDto from(Reservation r) {
        return new ReservationDto(r.getId(), r.getBook().getId(), r.getBook().getTitle(),
                r.getBook().getAuthor(), r.getReservationDateTime(), r.getExpiresAt(), r.getStatus().name());
    }
}
