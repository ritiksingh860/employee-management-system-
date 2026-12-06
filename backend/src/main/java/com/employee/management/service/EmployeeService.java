package com.employee.management.service;

import com.employee.management.dto.EmployeeRequest;
import com.employee.management.dto.EmployeeResponse;
import com.employee.management.entity.Employee;
import com.employee.management.entity.User;
import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.repository.EmployeeRepository;
import com.employee.management.repository.RoleRepository;
import com.employee.management.repository.UserRepository;
import com.employee.management.util.EmployeeCodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeCodeGenerator codeGenerator;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmployeeService(
        EmployeeRepository employeeRepository,
        UserRepository userRepository,
        RoleRepository roleRepository,
        EmployeeCodeGenerator codeGenerator,
        PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.codeGenerator = codeGenerator;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }

        String code = codeGenerator.generate();
        Employee employee = new Employee();
        apply(employee, request);
        employee.setEmployeeCode(code);
        employeeRepository.save(employee);

        String username = code.toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username already exists");
        }
        String temporaryPassword = generateTemporaryPassword();

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setRole(roleRepository.findByName("ROLE_VIEWER")
            .orElseThrow(() -> new IllegalStateException("ROLE_VIEWER migration data is missing")));
        user.setEmployee(employee);
        user.setEnabled("ACTIVE".equals(employee.getStatus()));
        userRepository.save(user);

        return toResponse(employee, user, temporaryPassword);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        if (!employee.getEmail().equalsIgnoreCase(request.email())
            && employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }
        apply(employee, request);
        employeeRepository.save(employee);

        User account = userRepository.findByEmployee_Id(id).orElse(null);
        if (account != null) {
            account.setEnabled("ACTIVE".equals(request.status()));
            userRepository.save(account);
        }
        return toResponse(employee, account, null);
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = findEmployee(id);
        userRepository.findByEmployee_Id(id).ifPresent(userRepository::delete);
        employeeRepository.delete(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        Employee employee = findEmployee(id);
        return toResponse(employee, userRepository.findByEmployee_Id(id).orElse(null), null);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String search, String department, Pageable pageable) {
        Specification<Employee> specification = Specification.where(
            searchAnd(search)
        ).and(departmentMatches(department));
        return employeeRepository.findAll(specification, pageable)
            .map(employee -> toResponse(
                employee,
                userRepository.findByEmployee_Id(employee.getId()).orElse(null),
                null
            ));
    }

    @Transactional(readOnly = true)
    public Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private Specification<Employee> searchAnd(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        String value = "%" + search.toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
            builder.like(builder.lower(root.get("firstName")), value),
            builder.like(builder.lower(root.get("lastName")), value),
            builder.like(builder.lower(root.get("email")), value),
            builder.like(builder.lower(root.get("employeeCode")), value)
        );
    }

    private Specification<Employee> departmentMatches(String department) {
        if (department == null || department.isBlank()) {
            return null;
        }
        return (root, query, builder) ->
            builder.equal(builder.lower(root.get("department")), department.toLowerCase());
    }

    private void apply(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim());
        employee.setPhone(request.phone());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status() == null ? "ACTIVE" : request.status());
    }

    private EmployeeResponse toResponse(Employee employee, User account, String initialPassword) {
        return new EmployeeResponse(
            employee.getId(),
            employee.getEmployeeCode(),
            employee.getFirstName(),
            employee.getLastName(),
            employee.getEmail(),
            employee.getPhone(),
            employee.getDepartment(),
            employee.getDesignation(),
            employee.getSalary(),
            employee.getJoiningDate(),
            employee.getStatus(),
            employee.getCreatedAt(),
            employee.getUpdatedAt(),
            account == null ? null : account.getUsername(),
            initialPassword
        );
    }

    private String generateTemporaryPassword() {
        byte[] bytes = new byte[18];
        secureRandom.nextBytes(bytes);
        return "EMS!" + bytesToHex(bytes) + "A1";
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder output = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            output.append(String.format("%02x", value));
        }
        return output.toString();
    }
}
