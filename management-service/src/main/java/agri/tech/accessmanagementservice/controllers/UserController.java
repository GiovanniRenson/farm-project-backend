package agri.tech.accessmanagementservice.controllers;

import agri.tech.accessmanagementservice.dto.ChangePasswordRequest;
import agri.tech.accessmanagementservice.dto.CreateUserRequest;
import agri.tech.accessmanagementservice.dto.ResetPasswordRequest;
import agri.tech.accessmanagementservice.dto.UpdateUserRequest;
import agri.tech.accessmanagementservice.dto.UserResponse;
import agri.tech.accessmanagementservice.service.UserService;
import agri.tech.accessmanagementservice.utils.ApiResponse;
import agri.tech.accessmanagementservice.utils.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "User Management", description = "Endpoints for managing users, accounts and passwords")
public class UserController {

    private final UserService userService;

    // ==================== CRUD ====================

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Create user", description = "Creates a new user account (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse user = userService.createUser(request);
        return ResponseHandler.created(user, "User created successfully");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Update user", description = "Updates an existing user's information (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        UserResponse user = userService.updateUser(id, request);
        return ResponseHandler.success(user, "User updated successfully");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their unique identifier")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        UserResponse user = userService.getUserById(id);
        return ResponseHandler.success(user);
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get user by username", description = "Retrieves a user by their username")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByUsername(
            @Parameter(description = "Username") @PathVariable String username) {
        UserResponse user = userService.getUserByUsername(username);
        return ResponseHandler.success(user);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "List all users", description = "Retrieves all users (Admin only)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> listUsers() {
        List<UserResponse> users = userService.listUsers();
        return ResponseHandler.success(users, "Users retrieved successfully");
    }

    // ==================== Account Status ====================

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Activate user", description = "Activates a deactivated user account (Admin only)")
    public ResponseEntity<ApiResponse<Void>> activateUser(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        userService.activateUser(id);
        return ResponseHandler.success(null, "User activated successfully");
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Deactivate user", description = "Deactivates an active user account (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        userService.deactivateUser(id);
        return ResponseHandler.success(null, "User deactivated successfully");
    }

    @PatchMapping("/{id}/lock")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Lock user", description = "Locks a user account to prevent login (Admin only)")
    public ResponseEntity<ApiResponse<Void>> lockUser(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        userService.lockUser(id);
        return ResponseHandler.success(null, "User locked successfully");
    }

    @PatchMapping("/{id}/unlock")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Unlock user", description = "Unlocks a locked user account (Admin only)")
    public ResponseEntity<ApiResponse<Void>> unlockUser(
            @Parameter(description = "User ID") @PathVariable UUID id) {
        userService.unlockUser(id);
        return ResponseHandler.success(null, "User unlocked successfully");
    }

    // ==================== Password Management ====================

    @PatchMapping("/{id}/change-password")
    @Operation(summary = "Change password", description = "Changes the user's password (requires current password)")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(id, request);
        return ResponseHandler.success(null, "Password changed successfully");
    }

    @PatchMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Reset password", description = "Resets a user's password without knowing the current one (Admin only)")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Parameter(description = "User ID") @PathVariable UUID id,
            @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(id, request);
        return ResponseHandler.success(null, "Password reset successfully");
    }
}
