package com.niyojana.security.service;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.workflow.dto.auth.LoginRequest;
import com.niyojana.engine.workflow.dto.auth.LoginResponse;
import com.niyojana.engine.workflow.dto.auth.TokenRefreshResponse;
import com.niyojana.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Core User Authentication Service.
 * 
 * Implements:
 * - BCrypt password verification.
 * - Multi-tenant user lookup (by email globally, or username scoped by institution).
 * - JWT access-token generation.
 * - Refresh-token session creation and atomic rotation via RefreshTokenService.
 * - Logout session revocation via refresh token or access token.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final SecurityStampService securityStampService;

    @Autowired
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            RefreshTokenService refreshTokenService,
            @Autowired(required = false) SecurityStampService securityStampService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.securityStampService = securityStampService;
    }

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            RefreshTokenService refreshTokenService) {
        this(userRepository, passwordEncoder, jwtTokenProvider, refreshTokenService, null);
    }

    /**
     * Authenticates user credentials and provisions new session tokens.
     */
    public AuthResult login(LoginRequest request, String ipAddress, String userAgent) {
        String identifier = request.getUsernameOrEmail() != null ? request.getUsernameOrEmail().trim() : "";
        String institutionId = request.getInstitutionId() != null ? request.getInstitutionId().trim() : null;

        User user = resolveUser(identifier, institutionId)
                .orElseThrow(() -> new BadCredentialsException("Invalid username/email or password"));

        if (!user.isActive()) {
            throw new DisabledException("Account is disabled. Please contact administrator.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username/email or password");
        }

        // Generate stateless JWT access token
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        long expiresIn = jwtTokenProvider.getExpirationSeconds();

        // Create refresh session in MongoDB
        RefreshTokenService.SessionTokenResult sessionResult = refreshTokenService.createSession(user, ipAddress, userAgent);

        LoginResponse response = new LoginResponse(
                accessToken,
                expiresIn,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getInstitutionId(),
                user.isMustChangePassword()
        );

        return new AuthResult(response, sessionResult.rawRefreshToken());
    }

    /**
     * Rotates refresh token and returns a fresh JWT access token.
     */
    public RefreshAuthResult refreshToken(String rawRefreshToken, String ipAddress, String userAgent) {
        RefreshTokenService.RotationResult rotationResult = refreshTokenService.rotateToken(rawRefreshToken, ipAddress, userAgent);

        User user = userRepository.findById(rotationResult.userId())
                .orElseThrow(() -> new BadCredentialsException("User associated with session not found"));

        if (!user.isActive()) {
            refreshTokenService.revokeAllUserSessions(user.getId(), "User account suspended");
            throw new DisabledException("Account is disabled. Please contact administrator.");
        }

        String newAccessToken = jwtTokenProvider.generateAccessToken(user);
        long expiresIn = jwtTokenProvider.getExpirationSeconds();

        TokenRefreshResponse response = new TokenRefreshResponse(newAccessToken, expiresIn);
        return new RefreshAuthResult(response, rotationResult.rawRefreshToken());
    }

    /**
     * Revokes user session family on logout using presented raw refresh token.
     */
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenService.revokeSessionByRawToken(rawRefreshToken);
        }
    }

    /**
     * Revokes all active user sessions on logout using presented Bearer access token.
     */
    public void logoutByAccessToken(String accessToken) {
        if (accessToken != null && !accessToken.isBlank()) {
            try {
                String userId = jwtTokenProvider.getUserIdFromToken(accessToken);
                if (userId != null && !userId.isBlank()) {
                    refreshTokenService.revokeAllUserSessions(userId, "User logout via access token");
                }
            } catch (Exception ignored) {
                // Token may already be expired or invalid; safe to ignore during logout
            }
        }
    }

    public void changePassword(String userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Current password does not match");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        userRepository.save(user);

        // Revoke all existing sessions and refresh tokens
        refreshTokenService.revokeAllUserSessions(userId, "Password changed");

        // Rotate security stamp immediately to revoke existing access tokens
        if (securityStampService != null) {
            securityStampService.rotateSecurityStamp(userId);
        } else {
            user.setSecurityStamp(java.util.UUID.randomUUID().toString().replace("-", ""));
            userRepository.save(user);
        }
    }

    /**
     * Resolves user by email or by institutionId + username.
     */
    private Optional<User> resolveUser(String identifier, String institutionId) {
        if (identifier.contains("@")) {
            return userRepository.findByEmailIgnoreCase(identifier);
        }

        if (institutionId != null && !institutionId.isBlank()) {
            return userRepository.findByInstitutionIdAndUsernameIgnoreCase(institutionId, identifier);
        }

        // Identifier is username without institutionId: try global tenant first (e.g. SUPER_ADMIN)
        Optional<User> globalUser = userRepository.findByInstitutionIdAndUsernameIgnoreCase("GLOBAL", identifier);
        if (globalUser.isPresent()) {
            return globalUser;
        }

        // Otherwise fallback to email lookup
        return userRepository.findByEmailIgnoreCase(identifier);
    }

    public record AuthResult(LoginResponse response, String rawRefreshToken) {}
    public record RefreshAuthResult(TokenRefreshResponse response, String rawRefreshToken) {}
}
