package com.employee.management.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProfileResponse(
    Long id,
    String employeeCode,
    String fullName,
    String email,
    String phone,
    String department,
    String designation,
    BigDecimal salary,
    LocalDate joiningDate,
    String status
) {
}
