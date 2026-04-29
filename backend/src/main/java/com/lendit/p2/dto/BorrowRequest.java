package com.lendit.p2.dto;

import jakarta.validation.constraints.NotNull;

public record BorrowRequest(@NotNull Long bookId) {}
