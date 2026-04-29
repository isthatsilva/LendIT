package com.lendit.p2.dto;

public record AuthResponse(String token, Long userId, String cardId, String name, String email, String role) {}
