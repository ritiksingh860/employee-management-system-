package com.employee.management.service;

import com.employee.management.dto.ChangePasswordRequest;
import com.employee.management.entity.User;
import com.employee.management.exception.UnauthorizedException;
import com.employee.management.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void changePassword(User account, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.currentPassword(), account.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        account.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(account);
    }
}
