package com.niyojana.bootstrap;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.workflow.service.InstitutionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class InitialDataBootstrapRunnerTests {

    private final Map<String, User> userDb = new HashMap<>();
    private final Map<String, Institution> instDb = new HashMap<>();

    private UserRepository userRepo;
    private InstitutionRepository instRepo;
    private InstitutionService instService;
    private PasswordEncoder passwordEncoder;
    private InitialDataBootstrapRunner runner;

    @BeforeEach
    void setUp() {
        userDb.clear();
        instDb.clear();
        System.clearProperty("bootstrap.superadmin.password");

        passwordEncoder = new BCryptPasswordEncoder(12);

        userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("count".equals(name)) {
                        return (long) userDb.size();
                    } else if ("existsByEmailIgnoreCase".equals(name)) {
                        String email = (String) args[0];
                        return userDb.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
                    } else if ("save".equals(name)) {
                        User u = (User) args[0];
                        if (u.getId() == null) u.setId("usr_" + UUID.randomUUID());
                        userDb.put(u.getId(), u);
                        return u;
                    }
                    return null;
                }
        );

        instRepo = (InstitutionRepository) Proxy.newProxyInstance(
                InstitutionRepository.class.getClassLoader(),
                new Class<?>[]{InstitutionRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("existsByCodeIgnoreCase".equals(name)) {
                        String code = (String) args[0];
                        return instDb.values().stream().anyMatch(i -> i.getCode().equalsIgnoreCase(code));
                    } else if ("save".equals(name)) {
                        Institution i = (Institution) args[0];
                        if (i.getId() == null) i.setId("inst_" + UUID.randomUUID());
                        instDb.put(i.getId(), i);
                        return i;
                    }
                    return null;
                }
        );

        instService = new InstitutionService(instRepo);
        runner = new InitialDataBootstrapRunner(userRepo, instRepo, instService, passwordEncoder);
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("bootstrap.superadmin.password");
    }

    @Test
    @DisplayName("Bootstrap executes cleanly when database is empty and secure password provided")
    void testBootstrap_SuccessfulExecution() {
        System.setProperty("bootstrap.superadmin.password", "ComplexSecureAdminPwd2026!");

        runner.run();

        assertEquals(1, userDb.size(), "Exactly 1 SUPER_ADMIN user should be created");
        User admin = userDb.values().iterator().next();
        assertEquals("GLOBAL", admin.getInstitutionId(), "Super Admin must belong to GLOBAL tenant");
        assertEquals("superadmin", admin.getUsername());
        assertEquals("superadmin@niyojana.gov.in", admin.getEmail());
        assertEquals(UserRole.SUPER_ADMIN, admin.getRole());
        assertTrue(admin.isActive());
        assertTrue(admin.isMustChangePassword(), "Super Admin must be flagged for password change on first login");
        assertTrue(passwordEncoder.matches("ComplexSecureAdminPwd2026!", admin.getPasswordHash()), "Password must be BCrypt hashed");

        assertEquals(1, instDb.size(), "Sample institution must be created");
        Institution inst = instDb.values().iterator().next();
        assertEquals("INST_CSE", inst.getCode());
        assertTrue(inst.isActive());
    }

    @Test
    @DisplayName("Bootstrap refuses to execute when user records already exist")
    void testBootstrap_RefusesWhenUsersExist() {
        System.setProperty("bootstrap.superadmin.password", "ComplexSecureAdminPwd2026!");
        User existingUser = new User("INST_OTHER", "existing", "exist@other.edu", "hash", "Existing", UserRole.TEACHER);
        existingUser.setId("usr-1");
        userDb.put("usr-1", existingUser);

        runner.run();

        assertEquals(1, userDb.size(), "No new user accounts must be added");
        assertEquals(0, instDb.size(), "No institution must be added when user bootstrap aborts");
    }

    @Test
    @DisplayName("Bootstrap aborts when password is not supplied or too short")
    void testBootstrap_AbortsWhenPasswordMissingOrShort() {
        // Missing
        runner.run();
        assertEquals(0, userDb.size());

        // Too short (< 8 chars)
        System.setProperty("bootstrap.superadmin.password", "short");
        runner.run();
        assertEquals(0, userDb.size());
    }
}
