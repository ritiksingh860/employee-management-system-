package com.employee.management.util;

import com.employee.management.repository.EmployeeRepository;
import org.springframework.stereotype.Component;

@Component
public class EmployeeCodeGenerator {

    private final EmployeeRepository employeeRepository;

    public EmployeeCodeGenerator(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public synchronized String generate() {
        long next = employeeRepository.count() + 1;
        String code;
        do {
            code = "EMP" + String.format("%03d", next++);
        } while (employeeRepository.findByEmployeeCodeIgnoreCase(code).isPresent());
        return code;
    }
}
