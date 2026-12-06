package com.employee.management.dto;

public record LoginResponse(
    String accessToken,
    String username,
    String role,
    long expiresInMs
) {
}
