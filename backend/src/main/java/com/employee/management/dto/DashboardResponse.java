package com.employee.management.dto;

public record DashboardResponse(
    long totalEmployees,
    long activeEmployees,
    long inactiveEmployees,
    long departmentCount
) {
}
