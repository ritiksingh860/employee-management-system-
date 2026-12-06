package com.employee.management.dto;

public record ResetPasswordResponse(
    String username,
    String temporaryPassword
) {
}
