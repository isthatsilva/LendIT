package com.lendit.p2.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
public class Donation {

    public enum Condition { NEW, GOOD, FAIR, POOR }
    public enum Status { RECEIVED, ACCEPTED_TO_CATALOG, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User donor;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    private String isbn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Condition condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.RECEIVED;

    @Column(nullable = false)
    private LocalDateTime donatedAt;

    public Donation() {}

    public Donation(User donor, String title, String author, String isbn, Condition condition) {
        this.donor = donor;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.condition = condition;
        this.donatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public User getDonor() { return donor; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public Condition getCondition() { return condition; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getDonatedAt() { return donatedAt; }
}
