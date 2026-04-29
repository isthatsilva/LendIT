package com.lendit.p2.dto;

import com.lendit.p2.model.Loan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanDto(Long id, Long bookId, String bookTitle, String bookAuthor,
                      LocalDateTime borrowDateTime, LocalDateTime dueDateTime,
                      LocalDateTime returnDateTime, BigDecimal hourlyRate,
                      BigDecimal dueAmount, String status) {
    public static LoanDto from(Loan l) {
        return new LoanDto(l.getId(), l.getBook().getId(), l.getBook().getTitle(),
                l.getBook().getAuthor(), l.getBorrowDateTime(), l.getDueDateTime(),
                l.getReturnDateTime(), l.getHourlyRate(), l.getDueAmount(), l.getStatus().name());
    }
}
