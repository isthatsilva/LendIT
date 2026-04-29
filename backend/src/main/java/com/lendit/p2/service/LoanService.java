package com.lendit.p2.service;

import com.lendit.p2.dto.LoanDto;
import com.lendit.p2.model.*;
import com.lendit.p2.repository.BookRepository;
import com.lendit.p2.repository.LoanRepository;
import com.lendit.p2.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanService {

    @Value("${app.kiosk.hourly-rate}")
    private BigDecimal hourlyRate;

    @Value("${app.kiosk.loan-hours}")
    private int loanHours;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final ReservationService reservationService;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository,
                       UserRepository userRepository, NotificationService notificationService,
                       ReservationService reservationService) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.reservationService = reservationService;
    }

    @Transactional
    public LoanDto borrow(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        if (book.getAvailabilityStatus() != Book.AvailabilityStatus.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Book is not available right now (status: " + book.getAvailabilityStatus() + ")");
        }

        LocalDateTime now = LocalDateTime.now();
        Loan loan = new Loan(user, book, now, now.plusHours(loanHours), hourlyRate);
        book.setAvailabilityStatus(Book.AvailabilityStatus.CHECKED_OUT);
        bookRepository.save(book);
        loan = loanRepository.save(loan);

        notificationService.send(user, Notification.NotifType.LOAN_CONFIRM,
                "Loan confirmation: " + book.getTitle(),
                String.format("You borrowed '%s'. Due back by %s. Rate: $%s/hour after due time.",
                        book.getTitle(), loan.getDueDateTime(), hourlyRate));

        return LoanDto.from(loan);
    }

    @Transactional
    public LoanDto returnBook(Long userId, Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (!loan.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your loan");
        }
        if (loan.getStatus() == Loan.Status.RETURNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This loan was already returned");
        }

        LocalDateTime now = LocalDateTime.now();
        loan.setReturnDateTime(now);
        loan.setDueAmount(calculateLateFee(loan, now));
        loan.setStatus(Loan.Status.RETURNED);
        loanRepository.save(loan);

        // Promote to RESERVED if someone reserved this book; else mark AVAILABLE
        Book book = loan.getBook();
        boolean promotedToReservation = reservationService.promoteNextReservationIfAny(book);
        if (!promotedToReservation) {
            book.setAvailabilityStatus(Book.AvailabilityStatus.AVAILABLE);
        }
        bookRepository.save(book);

        String feeMsg = loan.getDueAmount().compareTo(BigDecimal.ZERO) > 0
                ? String.format(" Late fee: $%s.", loan.getDueAmount())
                : " On time, no fee.";
        notificationService.send(loan.getUser(), Notification.NotifType.RETURN_CONFIRM,
                "Return confirmation: " + book.getTitle(),
                String.format("You returned '%s' at %s.%s", book.getTitle(), now, feeMsg));

        return LoanDto.from(loan);
    }

    /**
     * Late fee = ceil(hours overdue) * hourlyRate. Returns zero if not overdue.
     */
    public BigDecimal calculateLateFee(Loan loan, LocalDateTime returnAt) {
        if (!returnAt.isAfter(loan.getDueDateTime())) {
            return BigDecimal.ZERO;
        }
        long minutesOver = Duration.between(loan.getDueDateTime(), returnAt).toMinutes();
        long hoursOver = (minutesOver + 59) / 60; // round up to next full hour
        return loan.getHourlyRate().multiply(BigDecimal.valueOf(hoursOver))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public List<LoanDto> getUserLoans(Long userId) {
        return loanRepository.findByUserIdOrderByBorrowDateTimeDesc(userId)
                .stream().map(LoanDto::from).toList();
    }
}
