package com.employee.management.service;

import com.employee.management.dto.ProfileResponse;
import com.employee.management.entity.User;
import com.employee.management.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    public ProfileResponse getProfile(User account) {
        var employee = account.getEmployee();
        if (employee == null) {
            throw new ResourceNotFoundException("Employee profile not found");
        }
        return new ProfileResponse(
            employee.getId(),
            employee.getEmployeeCode(),
            employee.getFirstName() + " " + employee.getLastName(),
            employee.getEmail(),
            employee.getPhone(),
            employee.getDepartment(),
            employee.getDesignation(),
            employee.getSalary(),
            employee.getJoiningDate(),
            employee.getStatus()
        );
    }
}
