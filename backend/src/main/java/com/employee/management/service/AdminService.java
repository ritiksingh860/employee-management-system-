package com.employee.management.service;

import com.employee.management.dto.DashboardResponse;
import com.employee.management.dto.ResetPasswordResponse;
import com.employee.management.entity.Employee;
import com.employee.management.entity.User;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.repository.EmployeeRepository;
import com.employee.management.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class AdminService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public AdminService(
        EmployeeRepository employeeRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        long total = employeeRepository.count();
        long active = employeeRepository.findAll().stream()
            .filter(employee -> "ACTIVE".equalsIgnoreCase(employee.getStatus()))
            .count();
        long inactive = total - active;
        long departments = employeeRepository.findAll().stream()
            .map(Employee::getDepartment)
            .filter(department -> department != null && !department.isBlank())
            .distinct()
            .count();
        return new DashboardResponse(total, active, inactive, departments);
    }

    @Transactional
    public ResetPasswordResponse resetPassword(Long employeeId) {
        User account = userRepository.findByEmployee_Id(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Viewer account not found"));
        byte[] bytes = new byte[18];
        secureRandom.nextBytes(bytes);
        String temporary = "EMS!" + toHex(bytes) + "A1";
        account.setPassword(passwordEncoder.encode(temporary));
        userRepository.save(account);
        return new ResetPasswordResponse(account.getUsername(), temporary);
    }

    @Transactional
    public void setStatus(Long employeeId, String status) {
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        employee.setStatus(status);
        employeeRepository.save(employee);
        userRepository.findByEmployee_Id(employeeId).ifPresent(account -> {
            account.setEnabled("ACTIVE".equals(status));
            userRepository.save(account);
        });
    }

    private String toHex(byte[] bytes) {
        StringBuilder output = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            output.append(String.format("%02x", value));
        }
        return output.toString();
    }
}
