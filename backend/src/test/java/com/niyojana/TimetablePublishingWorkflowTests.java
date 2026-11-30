package com.niyojana;

import com.niyojana.engine.datamgmt.document.Timetable;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.TimetableRepository;
import com.niyojana.engine.execution.SchedulingExecutionService;
import com.niyojana.engine.workflow.service.TimetableService;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stage 5.3: Timetable Publishing Workflow & Validation Audit Gate Tests
 */
class TimetablePublishingWorkflowTests {

    private TimetableRepository timetableRepository;
    private TimetableService timetableService;
    private Map<String, Timetable> timetableDb;

    private static final String TENANT_A = "INST_CSE_A";
    private static final String ADMIN_ID = "admin-101";

    @BeforeEach
    void setUp() {
        timetableDb = new HashMap<>();

        timetableRepository = (TimetableRepository) Proxy.newProxyInstance(
                TimetableRepository.class.getClassLoader(),
                new Class<?>[]{TimetableRepository.class},
                (proxy, method, args) -> {
                    if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String id = (String) args[1];
                        return Optional.ofNullable(timetableDb.get(id));
                    } else if ("save".equals(method.getName())) {
                        Timetable t = (Timetable) args[0];
                        timetableDb.put(t.getId(), t);
                        return t;
                    }
                    return null;
                }
        );

        timetableService = new TimetableService(timetableRepository, null);

        TenantContextHolder.setContext(TenantContext.of(TENANT_A, "user-1", "user1", UserRole.INSTITUTION_ADMIN));
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clearContext();
    }

    @Test
    @DisplayName("Publishing fails if timetable has no validation report")
    void testPublishTimetable_NullValidationReport_ThrowsIllegalStateException() {
        Timetable draft = new Timetable(TENANT_A, "2026-2027", 5, "CSE", "job-1");
        draft.setId("tt-1");
        draft.setValidationReport(null);
        timetableDb.put("tt-1", draft);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                timetableService.publishTimetable("tt-1", ADMIN_ID)
        );

        assertTrue(ex.getMessage().contains("unvalidated or failed timetable"));
        assertEquals(TimetableStatus.DRAFT, draft.getStatus());
    }

    @Test
    @DisplayName("Publishing fails if timetable validation report indicates failed audit")
    void testPublishTimetable_FailedValidationReport_ThrowsIllegalStateException() {
        Timetable draft = new Timetable(TENANT_A, "2026-2027", 5, "CSE", "job-1");
        draft.setId("tt-1");
        ValidationReport failedReport = new ValidationReport(false, 10, List.of(
                new com.niyojana.engine.datamgmt.embedded.ValidationConflict("RULE", "T", "1", "s1", "conflict")
        ));
        draft.setValidationReport(failedReport);
        timetableDb.put("tt-1", draft);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                timetableService.publishTimetable("tt-1", ADMIN_ID)
        );

        assertTrue(ex.getMessage().contains("unvalidated or failed timetable"));
        assertEquals(TimetableStatus.DRAFT, draft.getStatus());
    }

    @Test
    @DisplayName("Publishing succeeds when timetable has passed independent validation")
    void testPublishTimetable_PassedValidationReport_TransitionsToPublished() {
        Timetable draft = new Timetable(TENANT_A, "2026-2027", 5, "CSE", "job-1");
        draft.setId("tt-1");
        draft.setStatus(TimetableStatus.DRAFT);
        ValidationReport passedReport = new ValidationReport(true, 10, List.of());
        draft.setValidationReport(passedReport);
        timetableDb.put("tt-1", draft);

        Timetable published = timetableService.publishTimetable("tt-1", ADMIN_ID);

        assertNotNull(published);
        assertEquals(TimetableStatus.PUBLISHED, published.getStatus());
        assertEquals(ADMIN_ID, published.getPublishedBy());
        assertNotNull(published.getPublishedAt());
        assertEquals(TimetableStatus.PUBLISHED, timetableDb.get("tt-1").getStatus());
    }
}
