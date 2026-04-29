package com.lendit.p2.dto;

import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(@NotNull Long bookId) {}
