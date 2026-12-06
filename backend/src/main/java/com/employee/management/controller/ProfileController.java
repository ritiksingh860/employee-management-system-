package com.employee.management.controller;

import com.employee.management.dto.ApiResponse;
import com.employee.management.dto.ChangePasswordRequest;
import com.employee.management.dto.ProfileResponse;
import com.employee.management.security.CustomUserDetails;
import com.employee.management.service.ProfileService;
import com.employee.management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viewer")
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ProfileResponse profile(@AuthenticationPrincipal CustomUserDetails principal) {
        return profileService.getProfile(principal.getUser());
    }

    @PutMapping("/change-password")
    public ApiResponse<Void> changePassword(
        @AuthenticationPrincipal CustomUserDetails principal,
        @Valid @RequestBody ChangePasswordRequest request
    ) {
        userService.changePassword(principal.getUser(), request);
        return ApiResponse.ok("Password changed", null);
    }
}
