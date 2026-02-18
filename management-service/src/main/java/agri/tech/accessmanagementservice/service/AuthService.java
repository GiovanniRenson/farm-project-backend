package agri.tech.accessmanagementservice.service;

import agri.tech.accessmanagementservice.dto.LoginRequest;
import agri.tech.accessmanagementservice.dto.RefreshTokenRequest;
import agri.tech.accessmanagementservice.dto.TokenResponse;

import java.util.Map;

public interface AuthService {

    TokenResponse login(LoginRequest request);

    void logout(String token);

    TokenResponse refreshToken(RefreshTokenRequest request);

    Map<String, Object> validateToken(String token);

    String generateAccessToken(String subject, String scope);

    String generateRefreshToken(String subject);
}
