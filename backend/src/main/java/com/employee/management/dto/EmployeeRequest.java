package com.employee.management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
    @NotBlank(message = "First name is required") String firstName,
    @NotBlank(message = "Last name is required") String lastName,
    @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,
    @Pattern(regexp = "^$|^[0-9+() -]{7,20}$", message = "Phone must be valid") String phone,
    String department,
    String designation,
    @PositiveOrZero(message = "Salary must not be negative") BigDecimal salary,
    @NotNull(message = "Joining date is required") LocalDate joiningDate,
    @Pattern(regexp = "ACTIVE|INACTIVE", message = "Status must be ACTIVE or INACTIVE") String status
) {
}
