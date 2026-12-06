package com.employee.management.dto;

import jakarta.validation.constraints.Pattern;

public record StatusRequest(
    @Pattern(regexp = "ACTIVE|INACTIVE", message = "Status must be ACTIVE or INACTIVE") String status
) {
}
