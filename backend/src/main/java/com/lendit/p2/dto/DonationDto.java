package com.lendit.p2.dto;

import com.lendit.p2.model.Donation;

import java.time.LocalDateTime;

public record DonationDto(Long id, String donorName, String title, String author,
                          String isbn, String condition, String status, LocalDateTime donatedAt) {
    public static DonationDto from(Donation d) {
        return new DonationDto(d.getId(), d.getDonor().getName(), d.getTitle(), d.getAuthor(),
                d.getIsbn(), d.getCondition().name(), d.getStatus().name(), d.getDonatedAt());
    }
}
