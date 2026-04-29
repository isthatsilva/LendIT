package com.lendit.p2.service;

import com.lendit.p2.dto.MonthlyReportDto;
import com.lendit.p2.model.*;
import com.lendit.p2.repository.BookRepository;
import com.lendit.p2.repository.DonationRepository;
import com.lendit.p2.repository.LoanRepository;
import com.lendit.p2.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final DonationRepository donationRepository;

    public ReportService(BookRepository bookRepository, LoanRepository loanRepository,
                         ReservationRepository reservationRepository, DonationRepository donationRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.donationRepository = donationRepository;
    }

    public MonthlyReportDto generateMonthlyReport() {
        YearMonth ym = YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        LocalDateTime startDt = start.atStartOfDay();
        LocalDateTime endDt = end.atTime(23, 59, 59);

        List<Loan> loans = loanRepository.findAll();

        long totalBooks = bookRepository.count();
        long activeLoans = loans.stream().filter(l -> l.getStatus() == Loan.Status.ACTIVE).count();
        long completedLoans = loans.stream()
                .filter(l -> l.getStatus() == Loan.Status.RETURNED)
                .filter(l -> l.getReturnDateTime() != null
                        && !l.getReturnDateTime().isBefore(startDt)
                        && !l.getReturnDateTime().isAfter(endDt))
                .count();
        long overdueLoans = loans.stream()
                .filter(l -> l.getStatus() == Loan.Status.ACTIVE)
                .filter(l -> l.getDueDateTime().isBefore(LocalDateTime.now()))
                .count();

        long newReservations = reservationRepository.findAll().stream()
                .filter(r -> !r.getReservationDateTime().isBefore(startDt)
                        && !r.getReservationDateTime().isAfter(endDt))
                .count();

        long acceptedDonations = donationRepository.findAll().stream()
                .filter(d -> d.getStatus() == Donation.Status.ACCEPTED_TO_CATALOG)
                .filter(d -> !d.getDonatedAt().isBefore(startDt)
                        && !d.getDonatedAt().isAfter(endDt))
                .count();

        BigDecimal totalLateFees = loans.stream()
                .filter(l -> l.getReturnDateTime() != null
                        && !l.getReturnDateTime().isBefore(startDt)
                        && !l.getReturnDateTime().isAfter(endDt))
                .map(Loan::getDueAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Top 5 most-borrowed (this month)
        Map<Long, Long> borrowCounts = loans.stream()
                .filter(l -> !l.getBorrowDateTime().isBefore(startDt)
                        && !l.getBorrowDateTime().isAfter(endDt))
                .collect(Collectors.groupingBy(l -> l.getBook().getId(), Collectors.counting()));

        List<Book> books = bookRepository.findAll();
        List<MonthlyReportDto.TopBook> top5 = borrowCounts.entrySet().stream()
                .sorted(Map.Entry.<Long,Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    Book b = books.stream().filter(x -> x.getId().equals(e.getKey())).findFirst().orElse(null);
                    return b == null ? null : new MonthlyReportDto.TopBook(b.getId(), b.getTitle(), b.getAuthor(), e.getValue());
                })
                .filter(x -> x != null)
                .toList();

        return new MonthlyReportDto(start, end, totalBooks, activeLoans, completedLoans,
                overdueLoans, newReservations, acceptedDonations, totalLateFees, top5);
    }
}
