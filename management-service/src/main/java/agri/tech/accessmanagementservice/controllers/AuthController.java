package agri.tech.accessmanagementservice.controllers;

import agri.tech.accessmanagementservice.dto.LoginRequest;
import agri.tech.accessmanagementservice.dto.RefreshTokenRequest;
import agri.tech.accessmanagementservice.dto.TokenResponse;
import agri.tech.accessmanagementservice.service.AuthService;
import agri.tech.accessmanagementservice.utils.ApiResponse;
import agri.tech.accessmanagementservice.utils.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user authentication and token management")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticates a user with username/password and returns JWT tokens")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseHandler.success(token, "Authentication successful");
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Logout", description = "Invalidates the current JWT token")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        authService.logout(token);
        return ResponseHandler.success(null, "Logged out successfully");
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Generates a new access token using a valid refresh token")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse token = authService.refreshToken(request);
        return ResponseHandler.success(token, "Token refreshed successfully");
    }

    @GetMapping("/validate")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Validate token", description = "Validates a JWT token and returns its claims")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validate(@RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        Map<String, Object> claims = authService.validateToken(token);
        return ResponseHandler.success(claims, "Token is valid");
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return authHeader;
    }
}
