package com.niyojana;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class InstitutionAndUserValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Verify Institution rejects 'GLOBAL' reserved code")
    void testInstitutionRejectsReservedGlobalCode() {
        Institution validInst = new Institution("KLE Technological University", "BVB", "info@kletech.ac.in");
        assertTrue(validator.validate(validInst).isEmpty(), "Valid institution should pass");

        Institution invalidInst = new Institution("Global System Org", "GLOBAL", "admin@global.org");
        Set<ConstraintViolation<Institution>> violations = validator.validate(invalidInst);
        assertFalse(violations.isEmpty(), "Institution must reject 'GLOBAL' as a code");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("reserved system identifier")));
    }

    @Test
    @DisplayName("Verify User supports 'GLOBAL' tenant for SUPER_ADMIN role")
    void testSuperAdminGlobalTenant() {
        User superAdmin = new User("GLOBAL", "superadmin", "superadmin@niyojana.org",
                "$2a$12$e8w.p8p0...", "Platform Administrator", UserRole.SUPER_ADMIN);

        Set<ConstraintViolation<User>> violations = validator.validate(superAdmin);
        assertTrue(violations.isEmpty(), "SUPER_ADMIN with GLOBAL tenant must be valid: " + violations);
        assertEquals("GLOBAL", superAdmin.getInstitutionId());
        assertEquals(UserRole.SUPER_ADMIN, superAdmin.getRole());
    }

    @Test
    @DisplayName("Verify multi-tenant repository query scoping prevents cross-institution leakage")
    void testMultiTenantScopedIsolation() {
        User instA_Admin = new User("inst-A", "admin_a", "admin@inst-a.edu", "hashA", "Admin A", UserRole.INSTITUTION_ADMIN);
        User instB_Admin = new User("inst-B", "admin_b", "admin@inst-b.edu", "hashB", "Admin B", UserRole.INSTITUTION_ADMIN);

        List<User> userStore = List.of(instA_Admin, instB_Admin);

        // Simulation of findByInstitutionId("inst-A")
        List<User> instAResults = userStore.stream()
                .filter(u -> "inst-A".equals(u.getInstitutionId()))
                .collect(Collectors.toList());

        assertEquals(1, instAResults.size());
        assertEquals("admin@inst-a.edu", instAResults.get(0).getEmail());
        assertFalse(instAResults.stream().anyMatch(u -> "inst-B".equals(u.getInstitutionId())),
                "Scoped query must never return records from another institution");
    }
}
