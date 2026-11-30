package com.niyojana.bootstrap;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.workflow.dto.CreateInstitutionRequest;
import com.niyojana.engine.workflow.service.InstitutionService;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

/**
 * Stage 4-9 Development & Deployment Bootstrap Runner
 * 
 * Provides safe, one-time initial provisioning for NIYOJANA:
 * 1. Strictly disabled by default; activates ONLY when 'niyojana.bootstrap.enabled=true'
 * 2. Securely reads initial credential from BOOTSTRAP_SUPER_ADMIN_PASSWORD environment variable
 * 3. Never hardcodes credentials or exposes public self-registration endpoints
 * 4. Idempotent & non-destructive: Refuses to execute if any user accounts or institutions exist
 * 5. Creates initial SUPER_ADMIN with institutionId = "GLOBAL" and mustChangePassword = true
 * 6. Creates initial sample institution INST_CSE through authorized institutional workflow
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "niyojana.bootstrap.enabled", havingValue = "true")
public class InitialDataBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialDataBootstrapRunner.class);

    public static final String DEFAULT_ADMIN_USERNAME = "superadmin";
    public static final String DEFAULT_ADMIN_EMAIL = "superadmin@niyojana.gov.in";
    public static final String DEFAULT_ADMIN_NAME = "System Super Administrator";

    public static final String SAMPLE_INST_CODE = "INST_CSE";
    public static final String SAMPLE_INST_NAME = "Computer Science & Engineering Institute";
    public static final String SAMPLE_INST_EMAIL = "admin@cse.niyojana.edu";

    private final UserRepository userRepository;
    private final InstitutionRepository institutionRepository;
    private final InstitutionService institutionService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public InitialDataBootstrapRunner(
            UserRepository userRepository,
            InstitutionRepository institutionRepository,
            InstitutionService institutionService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.institutionRepository = Objects.requireNonNull(institutionRepository, "institutionRepository must not be null");
        this.institutionService = Objects.requireNonNull(institutionService, "institutionService must not be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder must not be null");
    }

    @Override
    public void run(String... args) {
        log.info("[BOOTSTRAP] Executing NIYOJANA initial account and tenant provisioning check...");

        // Safety Invariant 1: Check existing users to prevent overwriting
        long userCount = userRepository.count();
        if (userCount > 0) {
            log.warn("[BOOTSTRAP ABORTED] Database already contains {} user(s). Refusing to overwrite existing accounts.", userCount);
            return;
        }

        // Safety Invariant 2: Check email collisions
        if (userRepository.existsByEmailIgnoreCase(DEFAULT_ADMIN_EMAIL)) {
            log.warn("[BOOTSTRAP ABORTED] Super admin email '{}' is already registered.", DEFAULT_ADMIN_EMAIL);
            return;
        }

        // Safety Invariant 3: Retrieve password securely from environment variable or system property
        String rawPassword = resolveBootstrapPassword();
        if (rawPassword == null || rawPassword.trim().length() < 8) {
            log.error("[BOOTSTRAP FAILED] BOOTSTRAP_SUPER_ADMIN_PASSWORD environment variable is missing or shorter than 8 characters. Bootstrap aborted.");
            return;
        }

        try {
            // Establish temporary global tenant context for authorized workflow execution
            TenantContextHolder.setContext(TenantContext.of(
                    TenantContext.GLOBAL_TENANT_ID,
                    "bootstrap_system_runner",
                    "bootstrap_system",
                    UserRole.SUPER_ADMIN
            ));

            // Step 1: Create initial SUPER_ADMIN
            String passwordHash = passwordEncoder.encode(rawPassword.trim());
            User superAdmin = new User(
                    TenantContext.GLOBAL_TENANT_ID,
                    DEFAULT_ADMIN_USERNAME,
                    DEFAULT_ADMIN_EMAIL,
                    passwordHash,
                    DEFAULT_ADMIN_NAME,
                    UserRole.SUPER_ADMIN
            );
            superAdmin.setActive(true);
            superAdmin.setMustChangePassword(true);
            superAdmin.setSecurityStamp(UUID.randomUUID().toString().replace("-", ""));

            User savedAdmin = userRepository.save(superAdmin);
            log.info("[BOOTSTRAP SUCCESS] Initial SUPER_ADMIN account provisioned: id={}, username={}, role={}, mustChangePassword=true",
                    savedAdmin.getId(), savedAdmin.getUsername(), savedAdmin.getRole());

            // Step 2: Create sample institution via authorized institutional workflow
            if (!institutionRepository.existsByCodeIgnoreCase(SAMPLE_INST_CODE)) {
                CreateInstitutionRequest instReq = new CreateInstitutionRequest(
                        SAMPLE_INST_NAME,
                        SAMPLE_INST_CODE,
                        SAMPLE_INST_EMAIL
                );
                Institution inst = institutionService.createInstitution(instReq);
                log.info("[BOOTSTRAP SUCCESS] Sample institution provisioned: code={}, name={}, active={}",
                        inst.getCode(), inst.getName(), inst.isActive());
            } else {
                log.info("[BOOTSTRAP] Institution '{}' already exists. Skipping institution creation.", SAMPLE_INST_CODE);
            }

            log.info("[BOOTSTRAP COMPLETE] Initial platform state is ready for user testing.");

        } finally {
            TenantContextHolder.clearContext();
        }
    }

    private String resolveBootstrapPassword() {
        String pwd = System.getenv("BOOTSTRAP_SUPER_ADMIN_PASSWORD");
        if (pwd != null && !pwd.isBlank()) {
            return pwd;
        }
        return System.getProperty("bootstrap.superadmin.password");
    }
}
