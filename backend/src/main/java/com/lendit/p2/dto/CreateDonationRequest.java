package com.lendit.p2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.lendit.p2.model.Donation;

public record CreateDonationRequest(
        @NotBlank String title,
        @NotBlank String author,
        String isbn,
        @NotNull Donation.Condition condition) {}
