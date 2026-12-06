package com.employee.management.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponse(
    Long id,
    String employeeCode,
    String firstName,
    String lastName,
    String email,
    String phone,
    String department,
    String designation,
    BigDecimal salary,
    LocalDate joiningDate,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String username,
    String initialPassword
) {
}
