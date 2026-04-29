package com.lendit.p2.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
public class Loan {

    public enum Status { ACTIVE, RETURNED, OVERDUE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false)
    private LocalDateTime borrowDateTime;

    @Column(nullable = false)
    private LocalDateTime dueDateTime;

    private LocalDateTime returnDateTime;

    /** Snapshot of the hourly rate at the time of borrowing.
     *  Storing this on the loan makes the bill stable even if pricing changes later. */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal hourlyRate;

    /** Computed late fee. Set on return. */
    @Column(precision = 8, scale = 2)
    private BigDecimal dueAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    public Loan() {}

    public Loan(User user, Book book, LocalDateTime borrowDateTime, LocalDateTime dueDateTime, BigDecimal hourlyRate) {
        this.user = user;
        this.book = book;
        this.borrowDateTime = borrowDateTime;
        this.dueDateTime = dueDateTime;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Book getBook() { return book; }
    public LocalDateTime getBorrowDateTime() { return borrowDateTime; }
    public LocalDateTime getDueDateTime() { return dueDateTime; }
    public LocalDateTime getReturnDateTime() { return returnDateTime; }
    public void setReturnDateTime(LocalDateTime returnDateTime) { this.returnDateTime = returnDateTime; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public BigDecimal getDueAmount() { return dueAmount; }
    public void setDueAmount(BigDecimal dueAmount) { this.dueAmount = dueAmount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
