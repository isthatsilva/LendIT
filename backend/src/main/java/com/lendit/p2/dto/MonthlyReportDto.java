package com.lendit.p2.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MonthlyReportDto(
        LocalDate periodStart,
        LocalDate periodEnd,
        long totalBooks,
        long activeLoans,
        long completedLoans,
        long overdueLoans,
        long newReservations,
        long acceptedDonations,
        BigDecimal totalLateFees,
        List<TopBook> mostBorrowed) {

    public record TopBook(Long bookId, String title, String author, long borrowCount) {}
}
