package com.lendit.p2.service;

import com.lendit.p2.dto.ReservationDto;
import com.lendit.p2.model.*;
import com.lendit.p2.repository.BookRepository;
import com.lendit.p2.repository.ReservationRepository;
import com.lendit.p2.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    private static final int PICKUP_WINDOW_HOURS = 24;

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReservationDto reserve(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        // Only meaningful to reserve a book that's checked out (or already reserved by someone else)
        if (book.getAvailabilityStatus() == Book.AvailabilityStatus.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This book is available now — borrow it directly instead of reserving.");
        }
        if (book.getAvailabilityStatus() == Book.AvailabilityStatus.MAINTENANCE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This book is in maintenance and cannot be reserved.");
        }

        boolean alreadyHas = reservationRepository.existsByUserIdAndBookIdAndStatusIn(
                userId, bookId, List.of(Reservation.Status.PENDING, Reservation.Status.AVAILABLE));
        if (alreadyHas) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have an active reservation for this book.");
        }

        Reservation r = new Reservation(user, book, LocalDateTime.now());
        r = reservationRepository.save(r);

        notificationService.send(user, Notification.NotifType.RESERVATION_CREATED,
                "Reservation created: " + book.getTitle(),
                "You're in line for '" + book.getTitle() + "'. We'll notify you when it's your turn.");

        return ReservationDto.from(r);
    }

    /**
     * Called by LoanService.returnBook when a book comes back.
     * If anyone has a PENDING reservation, promote the oldest one to AVAILABLE,
     * mark the book as RESERVED, and notify the user. Returns true if a reservation was promoted.
     */
    @Transactional
    public boolean promoteNextReservationIfAny(Book book) {
        Optional<Reservation> next = reservationRepository
                .findFirstByBookIdAndStatusOrderByReservationDateTimeAsc(book.getId(), Reservation.Status.PENDING);
        if (next.isEmpty()) return false;

        Reservation r = next.get();
        r.setStatus(Reservation.Status.AVAILABLE);
        r.setExpiresAt(LocalDateTime.now().plusHours(PICKUP_WINDOW_HOURS));
        reservationRepository.save(r);

        book.setAvailabilityStatus(Book.AvailabilityStatus.RESERVED);

        notificationService.send(r.getUser(), Notification.NotifType.RESERVATION_AVAILABLE,
                "Your reservation is ready: " + book.getTitle(),
                String.format("'%s' is available for pickup. Pick it up before %s or your reservation will expire.",
                        book.getTitle(), r.getExpiresAt()));
        return true;
    }

    @Transactional
    public void cancel(Long userId, Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        if (!r.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your reservation");
        }
        if (r.getStatus() != Reservation.Status.PENDING && r.getStatus() != Reservation.Status.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation cannot be cancelled in its current state");
        }
        r.setStatus(Reservation.Status.CANCELLED);
        reservationRepository.save(r);
    }

    public List<ReservationDto> getUserReservations(Long userId) {
        return reservationRepository.findByUserIdOrderByReservationDateTimeDesc(userId)
                .stream().map(ReservationDto::from).toList();
    }
}
