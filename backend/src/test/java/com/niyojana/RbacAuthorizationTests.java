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
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.security.config.SecurityConfig;
import com.niyojana.security.crypto.TokenEncryptionService;
import com.niyojana.security.jwt.CustomAccessDeniedHandler;
import com.niyojana.security.jwt.JwtAuthenticationEntryPoint;
import com.niyojana.security.jwt.JwtAuthenticationFilter;
import com.niyojana.security.jwt.JwtTokenProvider;
import com.niyojana.security.service.AuthService;
import com.niyojana.security.service.RefreshTokenService;
import com.niyojana.security.service.SecurityStampService;
import com.niyojana.security.tenant.TenantContextFilter;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Stage 4.5: Role-Based Access Control (RBAC) & Endpoint Authorization Verification
 * 
 * Tests the complete Spring Security authorization hierarchy:
 * 1. Public Authentication and System Endpoints
 * 2. Authenticated Profile & Credential Management
 * 3. Global Platform Administration (/api/v1/global/**)
 * 4. Institution Infrastructure Management (/api/v1/institutions/**)
 * 5. Education Workspace (/api/v1/education/**, /api/v1/timetables/generate)
 * 6. Transport Workspace (/api/v1/transport/**)
 * 7. Personal Workspace (/api/v1/personal/events/**)
 * 8. Zero-Trust Fallback (anyRequest().denyAll())
 * 9. Method-level security (@PreAuthorize)
 */
class RbacAuthorizationTests {

    private static final String JWT_SECRET = "TestJwtSecretKeyForRbacAuthorizationTestsMustBe32Bytes!";
    private static final Map<String, User> userDb = new ConcurrentHashMap<>();
    private static final Map<String, Institution> institutionDb = new ConcurrentHashMap<>();

    private AnnotationConfigWebApplicationContext context;
    private MockMvc mockMvc;
    private JwtTokenProvider jwtTokenProvider;

    private User superAdmin;
    private User institutionAdmin;
    private User teacher;
    private User student;
    private User transportCoordinator;
    private User driver;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        TenantContextHolder.clearContext();
        userDb.clear();
        institutionDb.clear();

        Institution activeInst = new Institution("Computer Science Institute", "INST_CSE", "cse@inst.edu");
        activeInst.setId("INST_CSE");
        activeInst.setActive(true);
        institutionDb.put("INST_CSE", activeInst);

        jwtTokenProvider = new JwtTokenProvider(JWT_SECRET, 900);

        // Instantiate users for each of the six approved roles
        superAdmin = createUser("usr_super", "super_admin", "admin@niyojana.org", UserRole.SUPER_ADMIN, "GLOBAL");
        institutionAdmin = createUser("usr_inst_admin", "admin_cse", "admin@cse.inst.edu", UserRole.INSTITUTION_ADMIN, "INST_CSE");
        teacher = createUser("usr_teacher", "prof_aditya", "aditya@cse.inst.edu", UserRole.TEACHER, "INST_CSE");
        student = createUser("usr_student", "student_rahul", "rahul@cse.inst.edu", UserRole.STUDENT, "INST_CSE");
        transportCoordinator = createUser("usr_transport", "coord_vijay", "vijay@cse.inst.edu", UserRole.TRANSPORT_COORDINATOR, "INST_CSE");
        driver = createUser("usr_driver", "driver_ramesh", "ramesh@cse.inst.edu", UserRole.DRIVER, "INST_CSE");

        // Initialize WebApplicationContext with real Spring Security filter chain and test endpoints
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new org.springframework.mock.web.MockServletContext());
        context.register(TestSecurityConfiguration.class);
        context.refresh();

        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
        SecurityContextHolder.clearContext();
        TenantContextHolder.clearContext();
    }

    private User createUser(String id, String username, String email, UserRole role, String instId) {
        User u = new User(instId, username, email, "$2a$12$dummyHash", username, role);
        u.setId(id);
        u.setActive(true);
        u.setSecurityStamp("STAMP_" + id);
        u.setVersion(1L);
        userDb.put(id, u);
        return u;
    }

    private String token(User user) {
        return jwtTokenProvider.generateAccessToken(user);
    }

    // =========================================================================
    // 1. PUBLIC AUTHENTICATION & SYSTEM ENDPOINTS
    // =========================================================================

    @Test
    @DisplayName("1. Public logout is accessible without authentication to evict cookies")
    void testPublicLogout_PermitAll() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Logged out successfully")));

        mockMvc.perform(post("/api/v1/auth/refresh/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    @DisplayName("2. GET /api/v1/auth/me requires authentication (401 without token, 200 with token)")
    void testAuthMe_RequiresAuthentication() throws Exception {
        // Without token -> 401 Unauthorized JSON
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")));

        // With token -> 200 OK with authorities and active tenant
        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is("usr_teacher")))
                .andExpect(jsonPath("$.role", is("TEACHER")))
                .andExpect(jsonPath("$.authorities", hasItem("ROLE_TEACHER")));
    }

    // =========================================================================
    // 2. GLOBAL PLATFORM ADMINISTRATION (/api/v1/global/**)
    // =========================================================================

    @Test
    @DisplayName("3. /api/v1/global/** permits SUPER_ADMIN in GLOBAL mode; rejects targeted mode and other roles with 403")
    void testGlobalAdministration_AccessControl() throws Exception {
        // SUPER_ADMIN in GLOBAL mode -> 200 OK
        mockMvc.perform(get("/api/v1/global/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Global stats")));

        // SUPER_ADMIN targeting an institution -> 403 Forbidden (must be in GLOBAL mode for platform operations)
        mockMvc.perform(get("/api/v1/global/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_CSE"))
                .andExpect(status().isForbidden());

        // INSTITUTION_ADMIN -> 403 Forbidden
        mockMvc.perform(get("/api/v1/global/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isForbidden());

        // TEACHER -> 403 Forbidden
        mockMvc.perform(get("/api/v1/global/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 3. INSTITUTION MANAGEMENT (/api/v1/institutions/**)
    // =========================================================================

    @Test
    @DisplayName("4. /api/v1/institutions/** mutation (POST/PUT/DELETE) is SUPER_ADMIN only; INSTITUTION_ADMIN rejected with 403")
    void testInstitutionMutation_SuperAdminOnly() throws Exception {
        // SUPER_ADMIN can create, update, delete institutions
        mockMvc.perform(post("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Institution created")));

        mockMvc.perform(put("/api/v1/institutions/INST_CSE")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/institutions/INST_CSE")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk());

        // INSTITUTION_ADMIN cannot mutate institutions (403 Forbidden)
        mockMvc.perform(post("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        mockMvc.perform(put("/api/v1/institutions/INST_CSE")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isForbidden());

        // TEACHER cannot mutate institutions (403 Forbidden)
        mockMvc.perform(post("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("5. GET /api/v1/institutions/** is accessible to SUPER_ADMIN and INSTITUTION_ADMIN; forbidden to other roles")
    void testInstitutionInspection_SuperAndInstAdminOnly() throws Exception {
        // SUPER_ADMIN -> 200 OK
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk());

        // INSTITUTION_ADMIN -> 200 OK
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        // TEACHER -> 403 Forbidden
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());

        // STUDENT -> 403 Forbidden
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        // DRIVER -> 403 Forbidden
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 4. EDUCATION WORKSPACE (/api/v1/education/**, /api/v1/timetables/generate)
    // =========================================================================

    @Test
    @DisplayName("6. Education infrastructure mutations (classes, rooms, subjects): SUPER_ADMIN & INSTITUTION_ADMIN only; TEACHER rejected")
    void testEducationInfrastructure_Mutations() throws Exception {
        // INSTITUTION_ADMIN can create classes, rooms, subjects
        mockMvc.perform(post("/api/v1/education/classes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Class created")));

        mockMvc.perform(post("/api/v1/education/rooms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/education/subjects")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        // TEACHER cannot create classes, rooms, subjects (403 Forbidden)
        mockMvc.perform(post("/api/v1/education/classes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/education/rooms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());

        // STUDENT cannot create classes (403 Forbidden)
        mockMvc.perform(post("/api/v1/education/classes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        // TRANSPORT_COORDINATOR cannot create classes (403 Forbidden)
        mockMvc.perform(post("/api/v1/education/classes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7. Timetable generation (/api/v1/timetables/generate): SUPER_ADMIN & INSTITUTION_ADMIN only; TEACHER & STUDENT rejected")
    void testTimetableGeneration_Permissions() throws Exception {
        // INSTITUTION_ADMIN -> 200 OK
        mockMvc.perform(post("/api/v1/timetables/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Timetable generation triggered")));

        // TEACHER -> 403 Forbidden
        mockMvc.perform(post("/api/v1/timetables/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());

        // STUDENT -> 403 Forbidden
        mockMvc.perform(post("/api/v1/timetables/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. GET /api/v1/education/**: SUPER_ADMIN, INSTITUTION_ADMIN, TEACHER, STUDENT allowed; Transport roles forbidden")
    void testEducationRead_Permissions() throws Exception {
        // All 4 education roles can read
        mockMvc.perform(get("/api/v1/education/catalog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/education/catalog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/education/catalog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isOk());

        // Transport roles forbidden from education workspace
        mockMvc.perform(get("/api/v1/education/catalog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/education/catalog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 5. TRANSPORT WORKSPACE (/api/v1/transport/**)
    // =========================================================================

    @Test
    @DisplayName("9. Transport resource & schedule mutations: SUPER_ADMIN, INST_ADMIN, TRANSPORT_COORDINATOR allowed; DRIVER, STUDENT, TEACHER rejected")
    void testTransportMutations_Permissions() throws Exception {
        // TRANSPORT_COORDINATOR can create routes, vehicles, schedules
        mockMvc.perform(post("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Route created")));

        mockMvc.perform(post("/api/v1/transport/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Vehicle created")));

        mockMvc.perform(post("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Schedule created")));

        // INSTITUTION_ADMIN can also mutate transport resources & schedules
        mockMvc.perform(post("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        // DRIVER cannot mutate transport routes/vehicles/schedules (403 Forbidden)
        mockMvc.perform(post("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isForbidden());

        // STUDENT & TEACHER cannot mutate transport resources or schedules (403 Forbidden)
        mockMvc.perform(post("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("10. GET /api/v1/transport/routes: SUPER_ADMIN, INST_ADMIN, TRANSPORT_COORDINATOR, DRIVER allowed; STUDENT & TEACHER forbidden")
    void testTransportRead_Permissions() throws Exception {
        // Transport-authorized roles can read routes
        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isOk());

        // Education roles forbidden from transport routes
        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("10b. Student & Driver transport authorization boundaries: Student reads schedules only; Driver reads schedules & routes but not fleet")
    void testStudentAndDriverTransportAccess_Boundaries() throws Exception {
        // 1. STUDENT permissions:
        // Student CAN read schedules
        mockMvc.perform(get("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isOk());

        // Student CANNOT read routes (403)
        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        // Student CANNOT read fleet vehicles (403)
        mockMvc.perform(get("/api/v1/transport/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isForbidden());

        // 2. DRIVER permissions:
        // Driver CAN read schedules
        mockMvc.perform(get("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isOk());

        // Driver CAN read routes
        mockMvc.perform(get("/api/v1/transport/routes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isOk());

        // Driver CANNOT read fleet vehicles (403)
        mockMvc.perform(get("/api/v1/transport/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isForbidden());

        // 3. TRANSPORT_COORDINATOR permissions:
        // Coordinator can read schedules, routes, and vehicles
        mockMvc.perform(get("/api/v1/transport/schedules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/transport/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(transportCoordinator)))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // 6. PERSONAL WORKSPACE (/api/v1/personal/events/**)
    // =========================================================================

    @Test
    @DisplayName("11. Personal events (/api/v1/personal/events/**): all 6 roles can access own events; cross-user access rejected")
    void testPersonalEvents_StrictUserIdOwnership() throws Exception {
        // Teacher accessing own personal events -> 200 OK
        mockMvc.perform(get("/api/v1/personal/events")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isOk());

        // Student accessing own personal events -> 200 OK
        mockMvc.perform(get("/api/v1/personal/events")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(student)))
                .andExpect(status().isOk());

        // Driver accessing own personal events -> 200 OK
        mockMvc.perform(get("/api/v1/personal/events")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(driver)))
                .andExpect(status().isOk());

        // Teacher creating event for self -> 200 OK
        mockMvc.perform(post("/api/v1/personal/events?ownerUserId=usr_teacher")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isOk());

        // INSTITUTION_ADMIN attempting to access teacher's personal event -> 403 Forbidden!
        // Preserves approved invariant: zero admin access to personal events
        mockMvc.perform(post("/api/v1/personal/events?ownerUserId=usr_teacher")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 7. DEFAULT-DENY FALLBACK (anyRequest().denyAll())
    // =========================================================================

    @Test
    @DisplayName("12. Default-Deny Fallback: Any unmapped URL is strictly rejected with 403 Forbidden for all roles")
    void testDefaultDeny_UnmappedRoutes() throws Exception {
        // Unauthenticated -> 401 Unauthorized (via JwtAuthenticationEntryPoint)
        mockMvc.perform(get("/api/v1/unmapped/resource"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")));

        // Authenticated as SUPER_ADMIN -> 403 Forbidden on unmapped routes (via anyRequest().denyAll())
        mockMvc.perform(get("/api/v1/unmapped/resource")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        // Authenticated as INSTITUTION_ADMIN -> 403 Forbidden on unmapped routes (via anyRequest().denyAll())
        mockMvc.perform(get("/api/v1/unmapped/resource")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(institutionAdmin)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));
    }

    // =========================================================================
    // 8. METHOD-LEVEL SECURITY (@PreAuthorize)
    // =========================================================================

    @Test
    @DisplayName("13. Method security: @PreAuthorize independently rejects unauthorized calls and emits 403 JSON")
    void testMethodSecurity_IndependentEnforcement() throws Exception {
        // Calling method with mismatched ownerId triggers @PreAuthorize rejection
        mockMvc.perform(post("/api/v1/personal/events?ownerUserId=usr_student")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(teacher)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));
    }

    // =========================================================================
    // TEST CONTROLLER & SPRING CONFIGURATION
    // =========================================================================

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @EnableMethodSecurity(prePostEnabled = true)
    @Import(SecurityConfig.class)
    static class TestSecurityConfiguration {

        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }

        @Bean
        public JwtTokenProvider jwtTokenProvider() {
            return new JwtTokenProvider(JWT_SECRET, 900);
        }

        @Bean
        public UserRepository userRepository() {
            return (UserRepository) Proxy.newProxyInstance(
                    UserRepository.class.getClassLoader(),
                    new Class<?>[]{UserRepository.class},
                    (proxy, method, args) -> {
                        if ("findById".equals(method.getName())) {
                            return Optional.ofNullable(userDb.get(args[0]));
                        }
                        return null;
                    }
            );
        }

        @Bean
        public InstitutionRepository institutionRepository() {
            return (InstitutionRepository) Proxy.newProxyInstance(
                    InstitutionRepository.class.getClassLoader(),
                    new Class<?>[]{InstitutionRepository.class},
                    (proxy, method, args) -> {
                        if ("findById".equals(method.getName())) {
                            return Optional.ofNullable(institutionDb.get(args[0]));
                        }
                        return null;
                    }
            );
        }

        @Bean
        public SecurityStampService securityStampService(UserRepository userRepository) {
            return new SecurityStampService(userRepository, 30, 1000);
        }

        @Bean
        public JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
            return new JwtAuthenticationEntryPoint(objectMapper);
        }

        @Bean
        public CustomAccessDeniedHandler customAccessDeniedHandler(ObjectMapper objectMapper) {
            return new CustomAccessDeniedHandler(objectMapper);
        }

        @Bean
        public JwtAuthenticationFilter jwtAuthenticationFilter(
                JwtTokenProvider jwtTokenProvider,
                SecurityStampService securityStampService,
                JwtAuthenticationEntryPoint entryPoint) {
            return new JwtAuthenticationFilter(jwtTokenProvider, securityStampService, entryPoint);
        }

        @Bean
        public TenantContextFilter tenantContextFilter(
                CustomAccessDeniedHandler accessDeniedHandler,
                InstitutionRepository institutionRepository,
                ObjectMapper objectMapper) {
            return new TenantContextFilter(accessDeniedHandler, institutionRepository, objectMapper);
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder(12);
        }

        @Bean
        public TokenEncryptionService tokenEncryptionService() {
            return new TokenEncryptionService(null, "v1");
        }

        @Bean
        public UserSessionRepository userSessionRepository() {
            return (UserSessionRepository) Proxy.newProxyInstance(
                    UserSessionRepository.class.getClassLoader(),
                    new Class<?>[]{UserSessionRepository.class},
                    (proxy, method, args) -> null
            );
        }

        @Bean
        public MongoOperations mongoOperations() {
            return (MongoOperations) Proxy.newProxyInstance(
                    MongoOperations.class.getClassLoader(),
                    new Class<?>[]{MongoOperations.class},
                    (proxy, method, args) -> null
            );
        }

        @Bean
        public RefreshTokenService refreshTokenService(
                UserSessionRepository sessionRepo,
                MongoOperations mongoOps,
                TokenEncryptionService encryptionService) {
            return new RefreshTokenService(sessionRepo, mongoOps, encryptionService);
        }

        @Bean
        public AuthService authService(
                UserRepository userRepo,
                PasswordEncoder passwordEncoder,
                JwtTokenProvider jwtTokenProvider,
                RefreshTokenService refreshTokenService) {
            return new AuthService(userRepo, passwordEncoder, jwtTokenProvider, refreshTokenService);
        }

        @Bean
        public AuthController authController(AuthService authService) {
            return new AuthController(authService, false, "/api/v1/auth");
        }

        @Bean
        public GlobalAuthExceptionHandler globalAuthExceptionHandler() {
            return new GlobalAuthExceptionHandler();
        }

        @Bean
        public RbacTestEndpointsController rbacTestEndpointsController() {
            return new RbacTestEndpointsController();
        }
    }

    @RestController
    static class RbacTestEndpointsController {

        // 1. Global
        @GetMapping("/api/v1/global/stats")
        @PreAuthorize("hasRole('SUPER_ADMIN') and T(com.niyojana.security.tenant.TenantContextHolder).isGlobal()")
        public ApiResponse getGlobalStats() {
            return ApiResponse.success("Global stats");
        }

        // 2. Institutions
        @GetMapping("/api/v1/institutions")
        public ApiResponse getInstitutions() {
            return ApiResponse.success("List of institutions");
        }

        @PostMapping("/api/v1/institutions")
        public ApiResponse createInstitution() {
            return ApiResponse.success("Institution created");
        }

        @PutMapping("/api/v1/institutions/{id}")
        public ApiResponse updateInstitution(@PathVariable String id) {
            return ApiResponse.success("Institution updated: " + id);
        }

        @DeleteMapping("/api/v1/institutions/{id}")
        public ApiResponse deleteInstitution(@PathVariable String id) {
            return ApiResponse.success("Institution deleted: " + id);
        }

        // 3. Education
        @GetMapping("/api/v1/education/catalog")
        public ApiResponse getEducationCatalog() {
            return ApiResponse.success("Education catalog");
        }

        @PostMapping("/api/v1/education/classes")
        public ApiResponse createClass() {
            return ApiResponse.success("Class created");
        }

        @PostMapping("/api/v1/education/rooms")
        public ApiResponse createRoom() {
            return ApiResponse.success("Room created");
        }

        @PostMapping("/api/v1/education/subjects")
        public ApiResponse createSubject() {
            return ApiResponse.success("Subject created");
        }

        @PostMapping("/api/v1/timetables/generate")
        public ApiResponse generateTimetable() {
            return ApiResponse.success("Timetable generation triggered");
        }

        // 4. Transport
        @GetMapping("/api/v1/transport/routes")
        public ApiResponse getTransportRoutes() {
            return ApiResponse.success("Transport routes");
        }

        @PostMapping("/api/v1/transport/routes")
        public ApiResponse createRoute() {
            return ApiResponse.success("Route created");
        }

        @GetMapping("/api/v1/transport/vehicles")
        public ApiResponse getTransportVehicles() {
            return ApiResponse.success("Transport vehicles");
        }

        @PostMapping("/api/v1/transport/vehicles")
        public ApiResponse createVehicle() {
            return ApiResponse.success("Vehicle created");
        }

        @GetMapping("/api/v1/transport/schedules")
        public ApiResponse getTransportSchedules() {
            return ApiResponse.success("Transport schedules");
        }

        @PostMapping("/api/v1/transport/schedules")
        public ApiResponse createSchedule() {
            return ApiResponse.success("Schedule created");
        }

        // 5. Personal Events
        @GetMapping("/api/v1/personal/events")
        public ApiResponse getPersonalEvents() {
            return ApiResponse.success("Personal events");
        }

        @PostMapping("/api/v1/personal/events")
        @PreAuthorize("authentication.principal.id == #ownerUserId")
        public ApiResponse createPersonalEvent(@RequestParam String ownerUserId) {
            return ApiResponse.success("Personal event created for " + ownerUserId);
        }

        // 6. Unmapped fallback route (to test anyRequest().denyAll())
        @GetMapping("/api/v1/unmapped/resource")
        public ApiResponse unmappedEndpoint() {
            return ApiResponse.success("Unmapped");
        }
    }
}
