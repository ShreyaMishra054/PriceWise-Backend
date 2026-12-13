package com.pricewise.user.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.enums.Role;
import com.pricewise.user.dto.UserDto;
import com.pricewise.user.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.pricewise.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @GetMapping("/api/users/me")
    public ResponseEntity<ApiResponse<UserDto>> profile(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getUserById(currentUser.id())));
    }

    @PutMapping("/api/users/me")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(
                authService.updateProfileName(currentUser.id(), body.get("name")),
                "Profile updated"
        ));
    }

    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDto>>> listUsers() {
        return ResponseEntity.ok(ApiResponse.ok(authService.listAllUsers()));
    }

    @PatchMapping("/api/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> updateUserAdmin(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Role role = body.containsKey("role") ? Role.valueOf(String.valueOf(body.get("role")).toUpperCase()) : null;
        Boolean enabled = body.containsKey("enabled") ? Boolean.valueOf(String.valueOf(body.get("enabled"))) : null;
        return ResponseEntity.ok(ApiResponse.ok(authService.updateUserAdmin(id, role, enabled), "User updated"));
    }
}
