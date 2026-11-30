package com.niyojana;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.document.PersonalEvent;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.PersonalEventRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.datamgmt.repository.UserSessionRepository;
import com.niyojana.engine.workflow.controller.GlobalAdminController;
import com.niyojana.engine.workflow.controller.GlobalAuthExceptionHandler;
import com.niyojana.engine.workflow.controller.PersonalEventController;
import com.niyojana.engine.workflow.dto.personal.CreatePersonalEventRequest;
import com.niyojana.engine.workflow.dto.personal.UpdatePersonalEventRequest;
import com.niyojana.engine.workflow.service.InstitutionService;
import com.niyojana.engine.workflow.service.PersonalEventService;
import com.niyojana.security.config.SecurityConfig;
import com.niyojana.security.jwt.CustomAccessDeniedHandler;
import com.niyojana.security.jwt.JwtAuthenticationEntryPoint;
import com.niyojana.security.jwt.JwtAuthenticationFilter;
import com.niyojana.security.jwt.JwtTokenProvider;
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
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Targeted Verification Suite:
 * 1. PersonalEvent direct cross-user access by ID (User A, User B, INSTITUTION_ADMIN, SUPER_ADMIN).
 * 2. Self-management across all six roles.
 * 3. GLOBAL context enforcement on /api/v1/global/**.
 * 4. Datastore failure fail-closed (503).
 */
class PersonalEventDirectCrossUserAccessTests {

    private static final String JWT_SECRET = "TestJwtSecretKeyForCrossUserAccessTestsMustBe32Bytes!";
    private static final Map<String, User> userDb = new ConcurrentHashMap<>();
    private static final Map<String, Institution> institutionDb = new ConcurrentHashMap<>();
    private static final Map<String, PersonalEvent> personalEventDb = new ConcurrentHashMap<>();
    private static boolean simulateDatastoreFailure = false;

    private AnnotationConfigWebApplicationContext context;
    private MockMvc mockMvc;
    private JwtTokenProvider jwtTokenProvider;
    private ObjectMapper objectMapper;

    private User userA;
    private User userB;
    private User instAdmin;
    private User superAdmin;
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
        personalEventDb.clear();
        simulateDatastoreFailure = false;

        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        Institution activeInst = new Institution("Test Institute", "INST_A", "inst@test.edu");
        activeInst.setId("INST_A");
        activeInst.setActive(true);
        institutionDb.put("INST_A", activeInst);

        Institution inactiveInst = new Institution("Inactive Institute", "INST_INACTIVE", "inactive@test.edu");
        inactiveInst.setId("INST_INACTIVE");
        inactiveInst.setActive(false);
        institutionDb.put("INST_INACTIVE", inactiveInst);

        jwtTokenProvider = new JwtTokenProvider(JWT_SECRET, 900);

        userA = createUser("usr_a", "user_a", "a@test.edu", UserRole.STUDENT, "INST_A");
        userB = createUser("usr_b", "user_b", "b@test.edu", UserRole.STUDENT, "INST_A");
        instAdmin = createUser("usr_admin", "admin_a", "admin@test.edu", UserRole.INSTITUTION_ADMIN, "INST_A");
        superAdmin = createUser("usr_super", "super_admin", "super@niyojana.org", UserRole.SUPER_ADMIN, "GLOBAL");
        teacher = createUser("usr_teacher", "teacher_a", "teacher@test.edu", UserRole.TEACHER, "INST_A");
        student = createUser("usr_student2", "student_2", "student2@test.edu", UserRole.STUDENT, "INST_A");
        transportCoordinator = createUser("usr_coord", "coord_a", "coord@test.edu", UserRole.TRANSPORT_COORDINATOR, "INST_A");
        driver = createUser("usr_driver", "driver_a", "driver@test.edu", UserRole.DRIVER, "INST_A");

        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new org.springframework.mock.web.MockServletContext());
        context.register(TestContextConfiguration.class);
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

    private PersonalEvent stagePersonalEvent(String id, String ownerUserId, String title) {
        PersonalEvent event = new PersonalEvent(ownerUserId, title, LocalDate.of(2026, 12, 1), "09:00", "10:00");
        event.setId(id);
        personalEventDb.put(id, event);
        return event;
    }

    // =========================================================================
    // 1. DIRECT CROSS-USER ACCESS ON PersonalEvent (BY ID)
    // =========================================================================

    @Test
    @DisplayName("1.1 User A retrieves their own event by ID -> HTTP 200 OK")
    void testUserA_RetrievesOwnEvent_Allowed() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Dentist Visit");

        mockMvc.perform(get("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("evt-001")))
                .andExpect(jsonPath("$.title", is("User A Dentist Visit")))
                .andExpect(jsonPath("$.userId", is(userA.getId())));
    }

    @Test
    @DisplayName("1.2 User B attempts to retrieve User A's event by ID -> HTTP 403 Forbidden")
    void testUserB_RetrievesUserAEvent_Forbidden() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Secret Event");

        mockMvc.perform(get("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userB)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("Access denied")));
    }

    @Test
    @DisplayName("1.3 User B attempts to update User A's event by ID -> HTTP 403 Forbidden")
    void testUserB_UpdatesUserAEvent_Forbidden() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Original Title");

        UpdatePersonalEventRequest req = new UpdatePersonalEventRequest();
        req.setTitle("Hacked Title By User B");

        mockMvc.perform(put("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Verify title was not modified
        assertEquals("User A Original Title", personalEventDb.get("evt-001").getTitle());
    }

    @Test
    @DisplayName("1.4 User B attempts to delete User A's event by ID -> HTTP 403 Forbidden")
    void testUserB_DeletesUserAEvent_Forbidden() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Important Meeting");

        mockMvc.perform(delete("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userB)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Verify event still exists
        assertNotNull(personalEventDb.get("evt-001"));
    }

    @Test
    @DisplayName("1.5 INSTITUTION_ADMIN attempts to retrieve, update, or delete User A's event -> HTTP 403 Forbidden")
    void testInstitutionAdmin_AccessUserAEvent_Forbidden() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Private Study");

        // GET by ID -> 403
        mockMvc.perform(get("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(instAdmin)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // PUT by ID -> 403
        UpdatePersonalEventRequest req = new UpdatePersonalEventRequest();
        req.setTitle("Admin Override Attempt");
        mockMvc.perform(put("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(instAdmin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        // DELETE by ID -> 403
        mockMvc.perform(delete("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(instAdmin)))
                .andExpect(status().isForbidden());

        assertNotNull(personalEventDb.get("evt-001"));
    }

    @Test
    @DisplayName("1.6 SUPER_ADMIN attempts to retrieve, update, or delete User A's event -> HTTP 403 Forbidden")
    void testSuperAdmin_AccessUserAEvent_Forbidden() throws Exception {
        stagePersonalEvent("evt-001", userA.getId(), "User A Private Personal Schedule");

        // Super Admin in GLOBAL mode -> 403
        mockMvc.perform(get("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Super Admin targeting User A's institution -> still 403 (Zero institutional keys on PersonalEvent)
        mockMvc.perform(get("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_A"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Super Admin DELETE -> 403
        mockMvc.perform(delete("/api/v1/personal/events/evt-001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isForbidden());

        assertNotNull(personalEventDb.get("evt-001"));
    }

    @Test
    @DisplayName("1.7 Nonexistent personal event ID returns HTTP 404 Not Found")
    void testNonexistentPersonalEvent_Returns404() throws Exception {
        mockMvc.perform(get("/api/v1/personal/events/evt-nonexistent")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userA)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    @DisplayName("1.8 All six roles can manage their own personal events")
    void testAllSixRoles_CanManageOwnEvents() throws Exception {
        List<User> allRoles = List.of(superAdmin, instAdmin, teacher, student, transportCoordinator, driver);

        int seq = 100;
        for (User u : allRoles) {
            String eventId = "evt-" + (seq++);
            stagePersonalEvent(eventId, u.getId(), "Event for " + u.getRole());

            // 1. Get by ID
            mockMvc.perform(get("/api/v1/personal/events/" + eventId)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(u)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(eventId)))
                    .andExpect(jsonPath("$.userId", is(u.getId())));

            // 2. Update by ID
            UpdatePersonalEventRequest updateReq = new UpdatePersonalEventRequest();
            updateReq.setTitle("Updated Title for " + u.getRole());
            mockMvc.perform(put("/api/v1/personal/events/" + eventId)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(u))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateReq)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title", is("Updated Title for " + u.getRole())));

            // 3. Delete by ID
            mockMvc.perform(delete("/api/v1/personal/events/" + eventId)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(u)))
                    .andExpect(status().isOk());

            assertNull(personalEventDb.get(eventId));
        }
    }

    // =========================================================================
    // 2. GLOBAL CONTEXT ENFORCEMENT ON /api/v1/global/**
    // =========================================================================

    @Test
    @DisplayName("2.1 SUPER_ADMIN without X-Target-Institution-Id accesses /api/v1/global/** -> HTTP 200 OK")
    void testSuperAdmin_WithoutTarget_AccessesGlobal_Allowed() throws Exception {
        mockMvc.perform(get("/api/v1/global/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.platformMode", is("GLOBAL")))
                .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    @DisplayName("2.2 SUPER_ADMIN targeting a valid institution receives HTTP 403 on /api/v1/global/**")
    void testSuperAdmin_WithValidTarget_AccessesGlobal_Forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/global/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_A"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    @DisplayName("2.3 Institutional users receive HTTP 403 on /api/v1/global/**")
    void testInstitutionalUsers_AccessGlobal_Forbidden() throws Exception {
        List<User> institutionalUsers = List.of(instAdmin, teacher, student, transportCoordinator, driver);

        for (User u : institutionalUsers) {
            mockMvc.perform(get("/api/v1/global/health")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(u)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status", is(403)));
        }
    }

    @Test
    @DisplayName("2.4 Targeting nonexistent or inactive institution is rejected with HTTP 403 JSON")
    void testTargetingNonexistentOrInactive_RejectedWith403() throws Exception {
        // Nonexistent institution
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "NONEXISTENT_INST"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        // Inactive institution
        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_INACTIVE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));
    }

    @Test
    @DisplayName("2.5 Datastore failure during targeting returns controlled HTTP 503 (fail-closed)")
    void testDatastoreFailureDuringTargeting_Returns503() throws Exception {
        simulateDatastoreFailure = true;

        mockMvc.perform(get("/api/v1/institutions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(superAdmin))
                        .header(TenantContextFilter.TARGET_INSTITUTION_HEADER, "INST_A"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status", is(503)))
                .andExpect(jsonPath("$.error", is("Service Unavailable")))
                .andExpect(jsonPath("$.message", containsString("fail-closed")));
    }

    // =========================================================================
    // Spring Security Test Configuration
    // =========================================================================

    @Configuration
    @EnableWebSecurity
    @EnableMethodSecurity
    @EnableWebMvc
    @Import(SecurityConfig.class)
    static class TestContextConfiguration {

        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper().registerModule(new JavaTimeModule());
        }

        @Bean
        public UserRepository userRepository() {
            return (UserRepository) Proxy.newProxyInstance(
                    UserRepository.class.getClassLoader(),
                    new Class<?>[]{UserRepository.class},
                    (proxy, method, args) -> {
                        if ("findById".equals(method.getName())) {
                            String id = (String) args[0];
                            return Optional.ofNullable(userDb.get(id));
                        } else if ("count".equals(method.getName())) {
                            return (long) userDb.size();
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
                        if (simulateDatastoreFailure) {
                            throw new DataAccessResourceFailureException("Simulated datastore connection timeout");
                        }
                        if ("findById".equals(method.getName())) {
                            String id = (String) args[0];
                            return Optional.ofNullable(institutionDb.get(id));
                        } else if ("findByCodeIgnoreCase".equals(method.getName())) {
                            String code = (String) args[0];
                            return institutionDb.values().stream()
                                    .filter(i -> i.getCode().equalsIgnoreCase(code))
                                    .findFirst();
                        } else if ("count".equals(method.getName())) {
                            return (long) institutionDb.size();
                        } else if ("findAll".equals(method.getName())) {
                            return new ArrayList<>(institutionDb.values());
                        }
                        return null;
                    }
            );
        }

        @Bean
        public PersonalEventRepository personalEventRepository() {
            return (PersonalEventRepository) Proxy.newProxyInstance(
                    PersonalEventRepository.class.getClassLoader(),
                    new Class<?>[]{PersonalEventRepository.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("findById".equals(name)) {
                            String id = (String) args[0];
                            return Optional.ofNullable(personalEventDb.get(id));
                        } else if ("save".equals(name)) {
                            PersonalEvent e = (PersonalEvent) args[0];
                            if (e.getId() == null) e.setId("evt-" + UUID.randomUUID());
                            personalEventDb.put(e.getId(), e);
                            return e;
                        } else if ("deleteById".equals(name)) {
                            String id = (String) args[0];
                            personalEventDb.remove(id);
                            return null;
                        } else if ("findByUserId".equals(name)) {
                            String uid = (String) args[0];
                            return personalEventDb.values().stream().filter(e -> e.getUserId().equals(uid)).toList();
                        } else if ("findByUserIdAndId".equals(name)) {
                            String uid = (String) args[0];
                            String id = (String) args[1];
                            return personalEventDb.values().stream().filter(e -> e.getUserId().equals(uid) && e.getId().equals(id)).findFirst();
                        }
                        return null;
                    }
            );
        }

        @Bean
        public JwtTokenProvider jwtTokenProvider() {
            return new JwtTokenProvider(JWT_SECRET, 900);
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
        public PersonalEventService personalEventService(PersonalEventRepository repo) {
            return new PersonalEventService(repo);
        }

        @Bean
        public PersonalEventController personalEventController(PersonalEventService svc) {
            return new PersonalEventController(svc);
        }

        @Bean
        public InstitutionService institutionService(InstitutionRepository repo) {
            return new InstitutionService(repo);
        }

        @Bean
        public GlobalAdminController globalAdminController(
                InstitutionService instSvc,
                InstitutionRepository instRepo,
                UserRepository userRepo) {
            return new GlobalAdminController(instSvc, instRepo, userRepo);
        }

        @Bean
        public GlobalAuthExceptionHandler globalAuthExceptionHandler() {
            return new GlobalAuthExceptionHandler();
        }
    }
}
