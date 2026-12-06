package com.employee.management.controller;

import com.employee.management.dto.ApiResponse;
import com.employee.management.dto.DashboardResponse;
import com.employee.management.dto.EmployeeRequest;
import com.employee.management.dto.EmployeeResponse;
import com.employee.management.dto.ResetPasswordResponse;
import com.employee.management.dto.StatusRequest;
import com.employee.management.service.AdminService;
import com.employee.management.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final EmployeeService employeeService;
    private final AdminService adminService;

    public AdminController(EmployeeService employeeService, AdminService adminService) {
        this.employeeService = employeeService;
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/employees")
    public Page<EmployeeResponse> all(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return employeeService.search(null, null, pageable);
    }

    @GetMapping("/employees/search")
    public Page<EmployeeResponse> search(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String department,
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return employeeService.search(search, department, pageable);
    }

    @GetMapping("/employees/{id}")
    public EmployeeResponse get(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @PostMapping("/employees")
    public ResponseEntity<ApiResponse<EmployeeResponse>> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok("Employee created", employeeService.create(request)));
    }

    @PutMapping("/employees/{id}")
    public ApiResponse<EmployeeResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody EmployeeRequest request
    ) {
        return ApiResponse.ok("Employee updated", employeeService.update(id, request));
    }

    @DeleteMapping("/employees/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ApiResponse.ok("Employee deleted", null);
    }

    @PostMapping("/employees/{id}/reset-password")
    public ApiResponse<ResetPasswordResponse> resetPassword(@PathVariable Long id) {
        return ApiResponse.ok("Password reset", adminService.resetPassword(id));
    }

    @PatchMapping("/employees/{id}/status")
    public ApiResponse<Void> status(
        @PathVariable Long id,
        @Valid @RequestBody StatusRequest request
    ) {
        adminService.setStatus(id, request.status());
        return ApiResponse.ok("Employee status updated", null);
    }
}
