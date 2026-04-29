package com.lendit.p2.repository;

import com.lendit.p2.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserIdOrderByBorrowDateTimeDesc(Long userId);
    List<Loan> findByStatusAndDueDateTimeBefore(Loan.Status status, LocalDateTime time);
}
