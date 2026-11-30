package com.niyojana;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.datamgmt.repository.UserSessionRepository;
import com.niyojana.engine.workflow.controller.AuthController;
import com.niyojana.engine.workflow.controller.GlobalAuthExceptionHandler;
import com.niyojana.engine.workflow.dto.auth.LoginRequest;
import com.niyojana.security.crypto.TokenEncryptionService;
import com.niyojana.security.jwt.JwtTokenProvider;
import com.niyojana.security.service.AuthService;
import com.niyojana.security.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Proxy;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthServiceAndControllerTests {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final Map<String, User> userEmailStore = new ConcurrentHashMap<>();
    private final Map<String, User> userIdStore = new ConcurrentHashMap<>();
    private final AtomicBoolean sessionRevoked = new AtomicBoolean(false);
    private final AtomicBoolean allSessionsRevoked = new AtomicBoolean(false);

    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private RefreshTokenService refreshTokenService;
    private AuthService authService;
    private AuthController authController;

    private User activeUser;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        userEmailStore.clear();
        userIdStore.clear();
        sessionRevoked.set(false);
        allSessionsRevoked.set(false);

        // Fast cost factor 4 for quick unit tests
        passwordEncoder = new BCryptPasswordEncoder(4);
        jwtTokenProvider = new JwtTokenProvider(null, 900);

        String rawPassword = "SecurePassword123!";
        String encoded = passwordEncoder.encode(rawPassword);

        activeUser = new User("inst-kle", "prof_patil", "patil@kletech.ac.in",
                encoded, "Prof. Patil", UserRole.TEACHER);
        activeUser.setId("user-patil-01");
        activeUser.setSecurityStamp("stamp-1111");
        activeUser.setActive(true);

        userEmailStore.put("patil@kletech.ac.in", activeUser);
        userIdStore.put("user-patil-01", activeUser);

        // Pure Java Dynamic Proxy for UserRepository
        UserRepository userRepository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    if ("findByEmailIgnoreCase".equals(method.getName())) {
                        String email = (String) args[0];
                        return Optional.ofNullable(userEmailStore.get(email.toLowerCase()));
                    }
                    if ("findById".equals(method.getName())) {
                        String id = (String) args[0];
                        return Optional.ofNullable(userIdStore.get(id));
                    }
                    return null;
                }
        );

        // Pure Java test subclass for RefreshTokenService
        UserSessionRepository sessionRepoProxy = (UserSessionRepository) Proxy.newProxyInstance(
                UserSessionRepository.class.getClassLoader(),
                new Class<?>[]{UserSessionRepository.class},
                (proxy, method, args) -> null
        );
        MongoOperations mongoOpsProxy = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> null
        );
        TokenEncryptionService encService = new TokenEncryptionService(null, "v1");

        refreshTokenService = new RefreshTokenService(sessionRepoProxy, mongoOpsProxy, encService) {
            @Override
            public SessionTokenResult createSession(User user, String ip, String ua) {
                return new SessionTokenResult("session-uuid-1.1.secret", "session-uuid-1", Instant.now().plus(7, ChronoUnit.DAYS));
            }

            @Override
            public RotationResult rotateToken(String rawRefreshToken, String ip, String ua) {
                if ("session-uuid-1.1.secretOld".equals(rawRefreshToken)) {
                    return RotationResult.success("session-uuid-1.2.secretNew", "user-patil-01", "inst-kle");
                }
                return super.rotateToken(rawRefreshToken, ip, ua);
            }

            @Override
            public void revokeSessionByRawToken(String rawRefreshToken) {
                sessionRevoked.set(true);
            }

            @Override
            public void revokeAllUserSessions(String userId, String reason) {
                allSessionsRevoked.set(true);
            }
        };

        authService = new AuthService(userRepository, passwordEncoder, jwtTokenProvider, refreshTokenService);
        authController = new AuthController(authService, false, "/api/v1/auth");

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalAuthExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Verify successful login returns 200, JWT access token in body, and refresh cookie scoped to /api/v1/auth")
    void testLoginSuccess() throws Exception {
        LoginRequest request = new LoginRequest("patil@kletech.ac.in", "SecurePassword123!");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.tokenType", is("Bearer")))
                .andExpect(jsonPath("$.userId", is("user-patil-01")))
                .andExpect(jsonPath("$.username", is("prof_patil")))
                .andExpect(jsonPath("$.role", is("TEACHER")))
                .andExpect(jsonPath("$.institutionId", is("inst-kle")))
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("niyojana_refresh_token=session-uuid-1.1.secret")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/api/v1/auth")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Strict")));
    }

    @Test
    @DisplayName("Verify login with wrong password returns 401 Unauthorized")
    void testLoginWrongPasswordReturns401() throws Exception {
        LoginRequest request = new LoginRequest("patil@kletech.ac.in", "WrongPassword!");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.message", containsString("Invalid username/email or password")));
    }

    @Test
    @DisplayName("Verify login for suspended account returns 403 Forbidden")
    void testLoginDisabledAccountReturns403() throws Exception {
        activeUser.setActive(false);

        LoginRequest request = new LoginRequest("patil@kletech.ac.in", "SecurePassword123!");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.message", containsString("Account is disabled")));
    }

    @Test
    @DisplayName("Verify login validation fails with 400 Bad Request if fields are blank")
    void testLoginValidationFailsBlankFields() throws Exception {
        LoginRequest request = new LoginRequest("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Validation failed")));
    }

    @Test
    @DisplayName("Verify refresh endpoint consumes cookie and returns fresh access token with updated cookie")
    void testRefreshWithCookieSuccess() throws Exception {
        String presentedToken = "session-uuid-1.1.secretOld";
        String rotatedToken = "session-uuid-1.2.secretNew";

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(new Cookie("niyojana_refresh_token", presentedToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.tokenType", is("Bearer")))
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("niyojana_refresh_token=" + rotatedToken)))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/api/v1/auth")));
    }

    @Test
    @DisplayName("Verify refresh endpoint returns 401 when refresh token is missing")
    void testRefreshMissingTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.message", containsString("Refresh token is missing")));
    }

    @Test
    @DisplayName("Verify browser logout to /api/v1/auth/logout receives cookie directly, revokes session, and evicts cookie")
    void testBrowserLogoutToAuthLogoutRevokesSessionAndClearsCookie() throws Exception {
        String token = "session-uuid-1.1.secret";

        // Browser calls /api/v1/auth/logout with cookie (which matches Path=/api/v1/auth)
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(new Cookie("niyojana_refresh_token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/api/v1/auth")));

        assertTrue(sessionRevoked.get(), "Session must be revoked in database when browser sends cookie to /api/v1/auth/logout");
    }

    @Test
    @DisplayName("Verify logout with Bearer access token revokes user sessions when cookie is absent")
    void testLogoutWithBearerTokenRevokesUserSessions() throws Exception {
        String accessToken = jwtTokenProvider.generateAccessToken(activeUser);

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));

        assertTrue(allSessionsRevoked.get(), "All user sessions must be revoked in database when logging out via Bearer token");
    }

    @Test
    @DisplayName("Verify production Secure cookie attribute is enforced when reverse proxy signals HTTPS")
    void testProductionSecureCookieEnforcedViaProxyHeader() throws Exception {
        LoginRequest request = new LoginRequest("patil@kletech.ac.in", "SecurePassword123!");

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Forwarded-Proto", "https")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Secure")));
    }
}
