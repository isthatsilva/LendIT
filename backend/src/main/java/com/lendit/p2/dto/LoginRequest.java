package com.lendit.p2.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String cardId, @NotBlank String password) {}
