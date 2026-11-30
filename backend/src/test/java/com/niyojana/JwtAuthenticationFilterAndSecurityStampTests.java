package com.niyojana;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.datamgmt.repository.UserSessionRepository;
import com.niyojana.engine.workflow.controller.AuthController;
import com.niyojana.engine.workflow.controller.GlobalAuthExceptionHandler;
import com.niyojana.security.crypto.TokenEncryptionService;
import com.niyojana.security.jwt.CustomAccessDeniedHandler;
import com.niyojana.security.jwt.JwtAuthenticationEntryPoint;
import com.niyojana.security.jwt.JwtAuthenticationFilter;
import com.niyojana.security.jwt.JwtTokenProvider;
import com.niyojana.security.principal.AuthenticatedUser;
import com.niyojana.security.service.AuthService;
import com.niyojana.security.service.RefreshTokenService;
import com.niyojana.security.service.SecurityStampService;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextFilter;
import com.niyojana.security.tenant.TenantContextHolder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JwtAuthenticationFilterAndSecurityStampTests {

    private final String testSecret = "TestJwtSecretKeyForAuthenticationFilterMustBe32BytesLong!";
    private final SecretKey signingKey = Keys.hmacShaKeyFor(testSecret.getBytes(StandardCharsets.UTF_8));

    private ObjectMapper objectMapper;
    private JwtTokenProvider jwtTokenProvider;
    private SecurityStampService securityStampService;
    private JwtAuthenticationEntryPoint authenticationEntryPoint;
    private CustomAccessDeniedHandler customAccessDeniedHandler;
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private TenantContextFilter tenantContextFilter;

    private final Map<String, User> userDb = new ConcurrentHashMap<>();
    private final Map<String, Institution> institutionDb = new ConcurrentHashMap<>();
    private final AtomicBoolean datastoreFailure = new AtomicBoolean(false);
    private final AtomicBoolean datastoreSaveFailure = new AtomicBoolean(false);
    private final AtomicBoolean institutionDatastoreFailure = new AtomicBoolean(false);
    private final AtomicInteger repositoryLookupCount = new AtomicInteger(0);

    private UserRepository userRepository;
    private InstitutionRepository institutionRepository;
    private User testUser;
    private User superAdminUser;
    private User instAdminUser;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        TenantContextHolder.clearContext();

        objectMapper = new ObjectMapper();
        jwtTokenProvider = new JwtTokenProvider(testSecret, 900);
        authenticationEntryPoint = new JwtAuthenticationEntryPoint(objectMapper);
        customAccessDeniedHandler = new CustomAccessDeniedHandler(objectMapper);

        userDb.clear();
        institutionDb.clear();
        datastoreFailure.set(false);
        datastoreSaveFailure.set(false);
        institutionDatastoreFailure.set(false);
        repositoryLookupCount.set(0);

        // Dynamic Proxy for UserRepository to track calls and simulate datastore outages
        userRepository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    if (datastoreFailure.get()) {
                        throw new DataAccessResourceFailureException("Simulated MongoDB Atlas Connection Failure (Fail-Closed Test)");
                    }
                    if ("findById".equals(method.getName())) {
                        repositoryLookupCount.incrementAndGet();
                        String id = (String) args[0];
                        User original = userDb.get(id);
                        if (original == null) {
                            return Optional.empty();
                        }
                        // Simulate MongoDB document deserialization (distinct instance, not shared pointer)
                        User copy = new User(original.getInstitutionId(), original.getUsername(), original.getEmail(),
                                original.getPasswordHash(), original.getFullName(), original.getRole());
                        copy.setId(original.getId());
                        copy.setActive(original.isActive());
                        copy.setSecurityStamp(original.getSecurityStamp());
                        copy.setVersion(original.getVersion());
                        return Optional.of(copy);
                    }
                    if ("save".equals(method.getName())) {
                        if (datastoreSaveFailure.get()) {
                            throw new DataAccessResourceFailureException("Simulated MongoDB Atlas Write Outage during Save (Fail-Closed Test)");
                        }
                        User u = (User) args[0];
                        if (u.getId() != null) {
                            Long currentVer = u.getVersion();
                            u.setVersion(currentVer != null ? currentVer + 1 : 1L);
                            userDb.put(u.getId(), u);
                        }
                        return u;
                    }
                    return null;
                }
        );

        // Dynamic Proxy for InstitutionRepository to validate target institutions
        institutionRepository = (InstitutionRepository) Proxy.newProxyInstance(
                InstitutionRepository.class.getClassLoader(),
                new Class<?>[]{InstitutionRepository.class},
                (proxy, method, args) -> {
                    if (institutionDatastoreFailure.get()) {
                        throw new DataAccessResourceFailureException("Simulated MongoDB Atlas Network Outage during Institution Lookup (Fail-Closed Test)");
                    }
                    if ("findById".equals(method.getName())) {
                        String id = (String) args[0];
                        return Optional.ofNullable(institutionDb.get(id));
                    }
                    if ("findByCodeIgnoreCase".equals(method.getName())) {
                        String code = ((String) args[0]).toUpperCase();
                        return institutionDb.values().stream()
                                .filter(inst -> inst.getCode() != null && inst.getCode().equalsIgnoreCase(code))
                                .findFirst();
                    }
                    return null;
                }
        );

        // Populate active and inactive institutions
        Institution activeInst = new Institution("Computer Science Institute", "INST_CSE", "contact@cse.inst.edu");
        activeInst.setId("INST_CSE");
        activeInst.setActive(true);
        institutionDb.put("INST_CSE", activeInst);

        Institution inactiveInst = new Institution("Suspended Institute", "INST_SUSPENDED", "contact@suspended.edu");
        inactiveInst.setId("INST_SUSPENDED");
        inactiveInst.setActive(false);
        institutionDb.put("INST_SUSPENDED", inactiveInst);

        securityStampService = new SecurityStampService(userRepository, 30, 1000);
        jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtTokenProvider, securityStampService, authenticationEntryPoint);
        tenantContextFilter = new TenantContextFilter(customAccessDeniedHandler, institutionRepository, objectMapper);

        // Setup institutional teacher user
        testUser = new User("INST_CSE", "prof_aditya", "aditya@inst.edu", "$2a$12$hash", "Dr. Aditya", UserRole.TEACHER);
        testUser.setId("usr_1001");
        testUser.setSecurityStamp("STAMP_ACTIVE_V1");
        testUser.setActive(true);
        testUser.setVersion(1L);
        userDb.put(testUser.getId(), testUser);

        // Setup institutional admin user
        instAdminUser = new User("INST_CSE", "admin_cse", "admin@cse.inst.edu", "$2a$12$hash", "CSE Admin", UserRole.INSTITUTION_ADMIN);
        instAdminUser.setId("usr_inst_admin");
        instAdminUser.setSecurityStamp("STAMP_INST_ADMIN_V1");
        instAdminUser.setActive(true);
        instAdminUser.setVersion(1L);
        userDb.put(instAdminUser.getId(), instAdminUser);

        // Setup global super admin user
        superAdminUser = new User("GLOBAL", "super_admin", "admin@niyojana.org", "$2a$12$hash", "System Admin", UserRole.SUPER_ADMIN);
        superAdminUser.setId("usr_admin");
        superAdminUser.setSecurityStamp("STAMP_GLOBAL_V1");
        superAdminUser.setActive(true);
        superAdminUser.setVersion(1L);
        userDb.put(superAdminUser.getId(), superAdminUser);
    }

    @Test
    @DisplayName("1. Stage 4.3 JwtAuthenticationFilter creates AuthenticatedUser principal without managing TenantContext")
    void testJwtAuthenticationFilter_EstablishesPrincipalOnly() throws ServletException, IOException {
        String token = jwtTokenProvider.generateAccessToken(testUser);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        FilterChain filterChain = (req, res) -> {
            chainInvoked.set(true);

            // Verify Spring Security Context
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth, "Authentication should be set in SecurityContextHolder");
            assertTrue(auth.isAuthenticated());
            assertTrue(auth.getPrincipal() instanceof AuthenticatedUser);

            AuthenticatedUser principal = (AuthenticatedUser) auth.getPrincipal();
            assertEquals("usr_1001", principal.getId());
            assertEquals("prof_aditya", principal.getUsername());
            assertEquals("aditya@inst.edu", principal.getEmail());
            assertEquals(UserRole.TEACHER, principal.getRole());
            assertEquals("INST_CSE", principal.getInstitutionId());
            assertEquals("STAMP_ACTIVE_V1", principal.getSecurityStamp());
            assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER")));

            // Invariant: JwtAuthenticationFilter MUST NOT establish TenantContext!
            assertNull(TenantContextHolder.getContext(), "JwtAuthenticationFilter must not manage TenantContext");
        };

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertTrue(chainInvoked.get(), "FilterChain should have been invoked");
        assertEquals(200, response.getStatus());
    }

    @Test
    @DisplayName("2. Stage 4.2 TenantContextFilter reads principal and establishes TenantContext")
    void testTenantContextFilter_EstablishesTenantContext() throws ServletException, IOException {
        // Pre-authenticate SecurityContext with AuthenticatedUser principal
        AuthenticatedUser principal = AuthenticatedUser.fromUser(testUser);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities()));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        FilterChain filterChain = (req, res) -> {
            chainInvoked.set(true);

            TenantContext tenantCtx = TenantContextHolder.getContext();
            assertNotNull(tenantCtx, "TenantContext must be established by TenantContextFilter");
            assertEquals("INST_CSE", tenantCtx.institutionId());
            assertEquals("usr_1001", tenantCtx.userId());
            assertEquals(UserRole.TEACHER, tenantCtx.role());
            assertEquals("INST_CSE", tenantCtx.getActiveTenantId());
            assertFalse(tenantCtx.isGlobal());
        };

        tenantContextFilter.doFilter(request, response, filterChain);

        assertTrue(chainInvoked.get());
        assertEquals(200, response.getStatus());
        // Cleaned up in finally
        assertNull(TenantContextHolder.getContext(), "TenantContext must be cleared in finally");
    }

    @Test
    @DisplayName("3. Filter Chain Ordering: JwtAuthenticationFilter runs BEFORE TenantContextFilter")
    void testFilterOrdering_JwtAuthBeforeTenantContext() throws ServletException, IOException {
        String token = jwtTokenProvider.generateAccessToken(testUser);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicBoolean innerChainInvoked = new AtomicBoolean(false);
        FilterChain innermostChain = (req, res) -> {
            innerChainInvoked.set(true);

            // Both SecurityContext and TenantContext should be active here
            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertNotNull(TenantContextHolder.getContext());
            assertEquals("INST_CSE", TenantContextHolder.getActiveTenantId());
        };

        // Chain order: JwtAuthenticationFilter -> TenantContextFilter -> innermostChain
        FilterChain pipeline = (req, res) -> tenantContextFilter.doFilter(req, res, innermostChain);
        jwtAuthenticationFilter.doFilter(request, response, pipeline);

        assertTrue(innerChainInvoked.get());
        assertNull(TenantContextHolder.getContext(), "TenantContext must be cleared after pipeline");
    }

    @Test
    @DisplayName("4. Missing Bearer token proceeds down chain unauthenticated")
    void testMissingBearerToken_ProceedsUnauthenticated() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/timetables");
        request.setServletPath("/api/v1/timetables");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        FilterChain filterChain = (req, res) -> {
            chainInvoked.set(true);
            assertNull(SecurityContextHolder.getContext().getAuthentication(), "Security context must remain unauthenticated");
            assertNull(TenantContextHolder.getContext(), "TenantContext must not be established");
        };

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertTrue(chainInvoked.get());
        assertEquals(200, response.getStatus());
    }

    @Test
    @DisplayName("5. Expired JWT is rejected with 401 Unauthorized")
    void testExpiredJwt_RejectedWith401() throws ServletException, IOException {
        Instant past = Instant.now().minus(Duration.ofHours(2));
        String expiredToken = Jwts.builder()
                .subject(testUser.getId())
                .claim("username", testUser.getUsername())
                .claim("email", testUser.getEmail())
                .claim("role", testUser.getRole().name())
                .claim("institutionId", testUser.getInstitutionId())
                .claim("stamp", testUser.getSecurityStamp())
                .issuedAt(Date.from(past.minus(Duration.ofHours(1))))
                .expiration(Date.from(past))
                .signWith(signingKey)
                .compact();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken);
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();
        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("expired"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(TenantContextHolder.getContext());
    }

    @Test
    @DisplayName("6. Invalid signature / forged token is rejected with 401 Unauthorized")
    void testInvalidSignature_RejectedWith401() throws ServletException, IOException {
        SecretKey attackerKey = Keys.hmacShaKeyFor("AttackerForgedKeyMustBeAtLeast32BytesLength!!".getBytes(StandardCharsets.UTF_8));
        String forgedToken = Jwts.builder()
                .subject(testUser.getId())
                .claim("username", testUser.getUsername())
                .claim("role", UserRole.SUPER_ADMIN.name())
                .claim("institutionId", "GLOBAL")
                .claim("stamp", testUser.getSecurityStamp())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 900000))
                .signWith(attackerKey)
                .compact();

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + forgedToken);
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();
        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Invalid JWT access token"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(TenantContextHolder.getContext());
    }

    @Test
    @DisplayName("7. Inactive or suspended user is rejected with 401 Unauthorized")
    void testInactiveUser_RejectedWith401() throws ServletException, IOException {
        testUser.setActive(false);
        userDb.put(testUser.getId(), testUser);

        String token = jwtTokenProvider.generateAccessToken(testUser);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();
        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(TenantContextHolder.getContext());
    }

    @Test
    @DisplayName("8. Security stamp mismatch (revoked token) is rejected with 401 Unauthorized")
    void testSecurityStampMismatch_RejectedWith401() throws ServletException, IOException {
        String token = jwtTokenProvider.generateAccessToken(testUser);

        // Security state change rotates stamp
        testUser.setSecurityStamp("STAMP_ROTATED_V2");
        testUser.setVersion(2L);
        userDb.put(testUser.getId(), testUser);
        securityStampService.invalidate(testUser.getId());

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();
        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("stamp mismatch"));
    }

    @Test
    @DisplayName("9. Bounded Caffeine cache hit and invalidation behavior")
    void testSecurityStampCacheHitAndInvalidation() {
        assertEquals(0, repositoryLookupCount.get());

        // First validation: cache miss
        boolean valid1 = securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1");
        assertTrue(valid1);
        assertEquals(1, repositoryLookupCount.get());

        // Second validation: cache hit
        boolean valid2 = securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1");
        assertTrue(valid2);
        assertEquals(1, repositoryLookupCount.get());

        // Invalidation
        securityStampService.invalidate(testUser.getId());

        // Third validation: cache miss again
        boolean valid3 = securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1");
        assertTrue(valid3);
        assertEquals(2, repositoryLookupCount.get());
    }

    @Test
    @DisplayName("10. Version-fenced invalidation prevents stale replica reads from repopulating cache")
    void testVersionFencePreventsStaleReplicaReads() {
        testUser.setSecurityStamp("STAMP_NEW_V3");
        testUser.setVersion(3L);

        securityStampService.invalidate(testUser.getId(), 3L);

        // Simulate stale replica read returning version 1
        User staleUser = new User("INST_CSE", "prof_aditya", "aditya@inst.edu", "hash", "Dr. Aditya", UserRole.TEACHER);
        staleUser.setId("usr_1001");
        staleUser.setSecurityStamp("STAMP_OLD_V1");
        staleUser.setVersion(1L);
        staleUser.setActive(true);
        userDb.put(testUser.getId(), staleUser);

        boolean staleAccepted = securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_OLD_V1");
        assertFalse(staleAccepted, "Stale read returning version < fence version must be rejected");

        // Fresh read with version 3
        userDb.put(testUser.getId(), testUser);
        boolean freshAccepted = securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_NEW_V3");
        assertTrue(freshAccepted);
    }

    @Test
    @DisplayName("11. Datastore outage fails closed: unverified tokens are never accepted")
    void testDatastoreOutage_FailsClosed() throws ServletException, IOException {
        String token = jwtTokenProvider.generateAccessToken(testUser);

        securityStampService.clearAll();
        datastoreFailure.set(true);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();
        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus(), "Datastore outage must fail closed with 401 Unauthorized");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(TenantContextHolder.getContext());
    }

    @Test
    @DisplayName("12. Super Admin institution targeting requires explicit authorization; validates nonexistent and inactive institutions")
    void testSuperAdminTargeting_ExplicitAuthorizationRequired() throws ServletException, IOException {
        // Authenticate as Super Admin
        AuthenticatedUser superAdminPrincipal = AuthenticatedUser.fromUser(superAdminUser);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        superAdminPrincipal, null, superAdminPrincipal.getAuthorities()));

        // Case A: Super Admin without explicit target header operates in GLOBAL platform mode
        MockHttpServletRequest reqNoTarget = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        reqNoTarget.setServletPath("/api/v1/auth/me");
        MockHttpServletResponse resNoTarget = new MockHttpServletResponse();

        tenantContextFilter.doFilter(reqNoTarget, resNoTarget, (req, res) -> {
            TenantContext ctx = TenantContextHolder.getContext();
            assertNotNull(ctx);
            assertTrue(ctx.isGlobal());
            assertEquals("GLOBAL", ctx.getActiveTenantId());
            assertFalse(ctx.canAccessInstitution("INST_CSE"), "Super Admin in GLOBAL mode cannot access institution without targeting");
            assertThrows(TenantAccessDeniedException.class, () -> ctx.enforceInstitutionAccess("INST_CSE"));
        });

        // Case B: Super Admin with valid active target institution acts on target
        MockHttpServletRequest reqWithTarget = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        reqWithTarget.setServletPath("/api/v1/auth/me");
        reqWithTarget.addHeader(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_CSE");
        MockHttpServletResponse resWithTarget = new MockHttpServletResponse();

        tenantContextFilter.doFilter(reqWithTarget, resWithTarget, (req, res) -> {
            TenantContext ctx = TenantContextHolder.getContext();
            assertNotNull(ctx);
            assertTrue(ctx.isTargeted());
            assertEquals("INST_CSE", ctx.getActiveTenantId());
            assertTrue(ctx.canAccessInstitution("INST_CSE"));
            assertFalse(ctx.canAccessInstitution("INST_OTHER"));
        });

        // Case C: Super Admin targeting nonexistent institution is rejected with 403
        MockHttpServletRequest reqNonexistent = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        reqNonexistent.setServletPath("/api/v1/auth/me");
        reqNonexistent.addHeader(TenantContextFilter.TARGET_INSTITUTION_HEADER, "GHOST_INST");
        MockHttpServletResponse resNonexistent = new MockHttpServletResponse();

        tenantContextFilter.doFilter(reqNonexistent, resNonexistent, (req, res) -> fail("Downstream chain must not execute"));
        assertEquals(403, resNonexistent.getStatus());
        assertTrue(resNonexistent.getContentAsString().contains("does not exist"));

        // Case D: Super Admin targeting inactive institution is rejected with 403
        MockHttpServletRequest reqInactive = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        reqInactive.setServletPath("/api/v1/auth/me");
        reqInactive.addHeader(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_SUSPENDED");
        MockHttpServletResponse resInactive = new MockHttpServletResponse();

        tenantContextFilter.doFilter(reqInactive, resInactive, (req, res) -> fail("Downstream chain must not execute"));
        assertEquals(403, resInactive.getStatus());
        assertTrue(resInactive.getContentAsString().contains("inactive or suspended"));
    }

    @Test
    @DisplayName("13. Institutional user cannot target other institutions via header (403 Forbidden)")
    void testInstitutionalUser_CannotTargetOtherInstitutions() throws ServletException, IOException {
        AuthenticatedUser teacherPrincipal = AuthenticatedUser.fromUser(testUser);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        teacherPrincipal, null, teacherPrincipal.getAuthorities()));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/me");
        request.setServletPath("/api/v1/auth/me");
        request.addHeader(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_ATTACKER_TARGET");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        tenantContextFilter.doFilter(request, response, (req, res) -> chainInvoked.set(true));

        assertFalse(chainInvoked.get(), "Downstream chain must not execute on unauthorized tenant switch");
        assertEquals(403, response.getStatus(), "Unauthorized tenant switch must yield 403 Forbidden");
        assertTrue(response.getContentAsString().contains("Unauthorized institution targeting"));
        assertNull(TenantContextHolder.getContext(), "TenantContext must remain null");
    }

    @Test
    @DisplayName("14. Institutional administrators possess zero access to private personal events")
    void testInstitutionalAdmin_CannotAccessPersonalEvents() {
        TenantContext instAdminTenant = TenantContext.of("INST_CSE", "admin_cse", "admin_cse", UserRole.INSTITUTION_ADMIN);

        // Can access own personal event
        assertTrue(instAdminTenant.canAccessPersonalEvent("admin_cse"));
        assertDoesNotThrow(() -> instAdminTenant.enforcePersonalEventAccess("admin_cse"));

        // CANNOT access personal event of another teacher or student in the same institution!
        assertFalse(instAdminTenant.canAccessPersonalEvent("usr_1001"));
        assertThrows(TenantAccessDeniedException.class,
                () -> instAdminTenant.enforcePersonalEventAccess("usr_1001"),
                "Institutional administrator access to personal events must be prohibited");
    }

    @Test
    @DisplayName("15. TenantContextFilter cleans up context in finally block even on unhandled exception")
    void testTenantContextFilter_CleansUpInFinallyOnException() {
        AuthenticatedUser principal = AuthenticatedUser.fromUser(testUser);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities()));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/data");
        request.setServletPath("/api/v1/data");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain throwingChain = (req, res) -> {
            assertNotNull(TenantContextHolder.getContext(), "TenantContext must be present inside chain");
            throw new RuntimeException("Simulated controller error");
        };

        assertThrows(RuntimeException.class, () -> tenantContextFilter.doFilter(request, response, throwingChain));

        // Invariant: Context MUST be cleared even when an unhandled exception occurred downstream
        assertNull(TenantContextHolder.getContext(), "TenantContextHolder must be null after exception");
    }

    @Test
    @DisplayName("16. MockMvc verification: securityStamp is REMOVED from /api/v1/auth/me response")
    void testProtectedMeEndpoint_OmitsSecurityStamp() throws Exception {
        MockMvc mockMvc = buildMockMvc();

        // 1. Calling /api/v1/auth/me without token -> 401
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error", is("Unauthorized")));

        // 2. Calling /api/v1/auth/me with valid Bearer token -> 200 with user profile & verified tenant
        String token = jwtTokenProvider.generateAccessToken(testUser);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is("usr_1001")))
                .andExpect(jsonPath("$.username", is("prof_aditya")))
                .andExpect(jsonPath("$.email", is("aditya@inst.edu")))
                .andExpect(jsonPath("$.role", is("TEACHER")))
                .andExpect(jsonPath("$.institutionId", is("INST_CSE")))
                .andExpect(jsonPath("$.activeTenantId", is("INST_CSE")))
                .andExpect(jsonPath("$.global", is(false)))
                .andExpect(jsonPath("$.authorities", hasItem("ROLE_TEACHER")))
                // Requirement 7: securityStamp must NOT be returned in public response!
                .andExpect(jsonPath("$.securityStamp").doesNotExist());
    }

    @Test
    @DisplayName("17. MockMvc: Institutional user targeting another institution returns standardized HTTP 403 JSON")
    void testMockMvc_InstitutionalUser_TargetingOtherInstitution_Returns403Json() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String token = jwtTokenProvider.generateAccessToken(testUser);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_OTHER_UNAUTHORIZED"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("Unauthorized institution targeting: user 'prof_aditya' belongs to 'INST_CSE' and cannot target 'INST_OTHER_UNAUTHORIZED'")))
                .andExpect(jsonPath("$.path", is("/api/v1/auth/me")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("18. MockMvc: Super Admin targeting nonexistent institution returns HTTP 403 JSON")
    void testMockMvc_SuperAdmin_TargetingNonexistentInstitution_Returns403Json() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String token = jwtTokenProvider.generateAccessToken(superAdminUser);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "GHOST_INSTITUTION"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("Target institution 'GHOST_INSTITUTION' does not exist")))
                .andExpect(jsonPath("$.path", is("/api/v1/auth/me")));
    }

    @Test
    @DisplayName("19. MockMvc: Super Admin targeting inactive institution returns HTTP 403 JSON")
    void testMockMvc_SuperAdmin_TargetingInactiveInstitution_Returns403Json() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String token = jwtTokenProvider.generateAccessToken(superAdminUser);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_SUSPENDED"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("Target institution 'INST_SUSPENDED' is inactive or suspended")))
                .andExpect(jsonPath("$.path", is("/api/v1/auth/me")));
    }

    @Test
    @DisplayName("20. MockMvc: Super Admin targeting valid active institution returns HTTP 200 with targeted tenant")
    void testMockMvc_SuperAdmin_TargetingValidActiveInstitution_Returns200() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String token = jwtTokenProvider.generateAccessToken(superAdminUser);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is("usr_admin")))
                .andExpect(jsonPath("$.role", is("SUPER_ADMIN")))
                .andExpect(jsonPath("$.institutionId", is("GLOBAL")))
                .andExpect(jsonPath("$.activeTenantId", is("INST_CSE")))
                .andExpect(jsonPath("$.global", is(false)))
                .andExpect(jsonPath("$.authorities", hasItem("ROLE_SUPER_ADMIN")));
    }

    @Test
    @DisplayName("21. Security Invariant: TenantContextFilter rejects null constructor dependencies")
    void testConstructor_RejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new TenantContextFilter(null, institutionRepository, objectMapper),
                "accessDeniedHandler cannot be null");
        assertThrows(NullPointerException.class,
                () -> new TenantContextFilter(customAccessDeniedHandler, null, objectMapper),
                "institutionRepository cannot be null (mandatory security boundary)");
        assertThrows(NullPointerException.class,
                () -> new TenantContextFilter(customAccessDeniedHandler, institutionRepository, null),
                "objectMapper cannot be null");
    }

    @Test
    @DisplayName("22. MockMvc: Super Admin targeting datastore failure returns controlled HTTP 503 Service Unavailable")
    void testMockMvc_SuperAdmin_TargetingDatastoreFailure_Returns503Json() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String token = jwtTokenProvider.generateAccessToken(superAdminUser);

        // Simulate MongoDB Atlas outage during institution targeting lookup
        institutionDatastoreFailure.set(true);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_CSE"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(503)))
                .andExpect(jsonPath("$.error", is("Service Unavailable")))
                .andExpect(jsonPath("$.message", containsString("Tenant verification datastore unavailable (fail-closed)")))
                .andExpect(jsonPath("$.path", is("/api/v1/auth/me")))
                .andExpect(jsonPath("$.timestamp").exists());

        // Confirm that NO targeted TenantContext was established!
        assertNull(TenantContextHolder.getContext(), "TenantContextHolder must remain null on datastore failure");
    }

    @Test
    @DisplayName("23. SecurityStampService: Programmatic rotation immediately invalidates all active access tokens")
    void testSecurityStampRotation_ImmediatelyInvalidatesOutstandingTokens() throws Exception {
        MockMvc mockMvc = buildMockMvc();
        String initialToken = jwtTokenProvider.generateAccessToken(testUser);

        // Verify initial token works
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + initialToken))
                .andExpect(status().isOk());

        // Rotate security stamp in MongoDB and eager cache update
        String newStamp = securityStampService.rotateSecurityStamp(testUser.getId());
        assertNotNull(newStamp);
        assertNotEquals("STAMP_ACTIVE_V1", newStamp);

        // Confirm user's security version in MongoDB was incremented and version fence was placed
        User persistedUser = userDb.get(testUser.getId());
        assertEquals(2L, persistedUser.getVersion(), "MongoDB entity version must be incremented upon successful rotation");
        assertEquals(2L, securityStampService.getFencedVersion(testUser.getId()), "Version fence must be placed at the incremented version");

        // Previous token must now be rejected immediately with 401 Unauthorized
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + initialToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error", is("Unauthorized")))
                .andExpect(jsonPath("$.message", containsString("Security stamp mismatch")));
    }

    @Test
    @DisplayName("24. SecurityStampService: Monitoring stats track hits, misses, evictions and hit rate")
    void testSecurityStampService_CacheMonitoringStats() {
        securityStampService.clearAll();
        assertEquals(0, securityStampService.getCacheSize());

        // First lookup: miss
        securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1");
        assertEquals(1, securityStampService.getMissCount());

        // Second lookup: hit
        securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1");
        assertEquals(1, securityStampService.getHitCount());
        assertTrue(securityStampService.getHitRate() > 0.0);
        assertTrue(securityStampService.getCacheSize() >= 1);
    }

    @Test
    @DisplayName("25. JwtAuthenticationFilter: Public logout endpoint does not block on expired Bearer token")
    void testPublicLogout_WithExpiredBearerToken_DoesNotBlockLogout() throws Exception {
        MockMvc mockMvc = buildMockMvc();

        Instant past = Instant.now().minus(Duration.ofHours(3));
        String expiredToken = Jwts.builder()
                .subject(testUser.getId())
                .claim("username", testUser.getUsername())
                .claim("email", testUser.getEmail())
                .claim("role", testUser.getRole().name())
                .claim("institutionId", testUser.getInstitutionId())
                .claim("stamp", testUser.getSecurityStamp())
                .issuedAt(Date.from(past.minus(Duration.ofHours(1))))
                .expiration(Date.from(past))
                .signWith(signingKey)
                .compact();

        // Calling POST /api/v1/auth/logout with expired Bearer token should NOT fail with 401
        // It succeeds and performs RFC 6265 cookie eviction
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Logged out successfully")));
    }

    @Test
    @DisplayName("26. SecurityStampService: Persistence failure in rotateSecurityStamp fails safely without caching unpersisted stamp")
    void testSecurityStampRotation_PersistenceFailure_FailsSafelyWithoutCachingUnpersistedStamp() {
        // Ensure cache is populated with original stamp
        assertTrue(securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1"));

        // Simulate write outage during save
        datastoreSaveFailure.set(true);

        org.springframework.security.authentication.AuthenticationServiceException ex = assertThrows(
                org.springframework.security.authentication.AuthenticationServiceException.class,
                () -> securityStampService.rotateSecurityStamp(testUser.getId()),
                "Datastore save failure during rotation must throw AuthenticationServiceException"
        );
        assertTrue(ex.getMessage().contains("fail-closed"));

        // Confirm MongoDB persistence did NOT change the user's stamp or version
        datastoreSaveFailure.set(false);
        User persistedUser = userDb.get(testUser.getId());
        assertEquals("STAMP_ACTIVE_V1", persistedUser.getSecurityStamp(), "Persisted security stamp must remain unchanged on save failure");
        assertEquals(1L, persistedUser.getVersion(), "Persisted entity version must remain unchanged on save failure");

        // Confirm that the cache does not hold any unpersisted stamp and re-verification of the original stamp succeeds
        assertTrue(securityStampService.validateSecurityStamp(testUser.getId(), "STAMP_ACTIVE_V1"),
                "Original persisted stamp must remain valid and verifiable");
    }

    private MockMvc buildMockMvc() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);
        TokenEncryptionService encryptionService = new TokenEncryptionService(null, "v1");
        UserSessionRepository sessionRepo = (UserSessionRepository) Proxy.newProxyInstance(
                UserSessionRepository.class.getClassLoader(),
                new Class<?>[]{UserSessionRepository.class},
                (proxy, method, args) -> null
        );
        MongoOperations mongoOps = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> null
        );
        RefreshTokenService refreshTokenService = new RefreshTokenService(sessionRepo, mongoOps, encryptionService);
        AuthService authService = new AuthService(userRepository, passwordEncoder, jwtTokenProvider, refreshTokenService);
        AuthController authController = new AuthController(authService, false, "/api/v1/auth");

        return MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalAuthExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .addFilters(jwtAuthenticationFilter, tenantContextFilter)
                .build();
    }
}
