package agri.tech.accessmanagementservice.service.impl;

import agri.tech.accessmanagementservice.dto.LoginRequest;
import agri.tech.accessmanagementservice.dto.RefreshTokenRequest;
import agri.tech.accessmanagementservice.dto.TokenResponse;
import agri.tech.accessmanagementservice.exceptions.BusinessException;
import agri.tech.accessmanagementservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    private static final Duration ACCESS_TOKEN_EXPIRY = Duration.ofMinutes(15);
    private static final Duration REFRESH_TOKEN_EXPIRY = Duration.ofDays(7);
    private static final String ISSUER = "management-service";

    @Override
    public TokenResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            String subject = authentication.getName();
            String scope = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));

            String accessToken = generateAccessToken(subject, scope);

            TokenResponse.TokenResponseBuilder responseBuilder = TokenResponse.builder()
                    .accessToken(accessToken)
                    .tokenType("Bearer")
                    .expiresIn(ACCESS_TOKEN_EXPIRY.toSeconds());

            if (request.isWithRefreshToken()) {
                String refreshToken = generateRefreshToken(subject);
                responseBuilder.refreshToken(refreshToken);
            }

            return responseBuilder.build();
        } catch (BadCredentialsException e) {
            throw BusinessException.unauthorized("Invalid username or password");
        }
    }

    @Override
    public void logout(String token) {

    }

    @Override
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        try {
            Jwt decodedJwt = jwtDecoder.decode(request.getRefreshToken());
            String subject = decodedJwt.getSubject();

            UserDetails userDetails = userDetailsService.loadUserByUsername(subject);
            String scope = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));

            String accessToken = generateAccessToken(subject, scope);
            String newRefreshToken = generateRefreshToken(subject);

            return TokenResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(ACCESS_TOKEN_EXPIRY.toSeconds())
                    .build();
        } catch (JwtException e) {
            throw BusinessException.tokenExpired("Invalid or expired refresh token");
        }
    }

    @Override
    public Map<String, Object> validateToken(String token) {
        return null;
    }

    @Override
    public String generateAccessToken(String subject, String scope) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plus(ACCESS_TOKEN_EXPIRY))
                .issuer(ISSUER)
                .claim("scope", scope)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    @Override
    public String generateRefreshToken(String subject) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plus(REFRESH_TOKEN_EXPIRY))
                .issuer(ISSUER)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}
