package com.stockly.backend.dto;

public record LoginRequest(
        String email,
        String password
) {
}
