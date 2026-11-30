package com.niyojana;

import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.enums.ConstraintAuditAction;
import com.niyojana.engine.datamgmt.enums.ConstraintStatus;
import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.*;
import com.niyojana.engine.workflow.dto.education.CreateAcademicClassRequest;
import com.niyojana.engine.workflow.dto.education.CreateConstraintRequest;
import com.niyojana.engine.workflow.service.EducationService;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stage 5.4: Education Resource Services & Multi-Tenant Boundaries Tests
 */
class EducationServiceTests {

    private AcademicClassRepository classRepo;
    private ClassroomRepository roomRepo;
    private SubjectRepository subjectRepo;
    private TeacherRepository teacherRepo;
    private TimeSlotRepository slotRepo;
    private ConstraintEntityRepository constraintRepo;
    private ConstraintAuditLogRepository auditRepo;

    private EducationService educationService;

    private Map<String, AcademicClass> classDb = new HashMap<>();
    private Map<String, ConstraintEntity> constraintDb = new HashMap<>();
    private List<ConstraintAuditLog> auditDb = new ArrayList<>();

    private static final String TENANT_1 = "INST_ALPHA";
    private static final String USER_1 = "user-101";

    @BeforeEach
    void setUp() {
        classDb.clear();
        constraintDb.clear();
        auditDb.clear();

        classRepo = (AcademicClassRepository) Proxy.newProxyInstance(
                AcademicClassRepository.class.getClassLoader(),
                new Class<?>[]{AcademicClassRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        AcademicClass c = (AcademicClass) args[0];
                        if (c.getId() == null) c.setId("cls-" + UUID.randomUUID());
                        classDb.put(c.getId(), c);
                        return c;
                    } else if ("findByInstitutionId".equals(method.getName())) {
                        return classDb.values().stream().filter(c -> c.getInstitutionId().equals(args[0])).toList();
                    }
                    return null;
                }
        );

        constraintRepo = (ConstraintEntityRepository) Proxy.newProxyInstance(
                ConstraintEntityRepository.class.getClassLoader(),
                new Class<?>[]{ConstraintEntityRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        ConstraintEntity c = (ConstraintEntity) args[0];
                        if (c.getId() == null) c.setId("c-" + UUID.randomUUID());
                        constraintDb.put(c.getId(), c);
                        return c;
                    } else if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String id = (String) args[1];
                        return Optional.ofNullable(constraintDb.get(id));
                    }
                    return null;
                }
        );

        auditRepo = (ConstraintAuditLogRepository) Proxy.newProxyInstance(
                ConstraintAuditLogRepository.class.getClassLoader(),
                new Class<?>[]{ConstraintAuditLogRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        ConstraintAuditLog a = (ConstraintAuditLog) args[0];
                        auditDb.add(a);
                        return a;
                    } else if ("findByInstitutionIdAndConstraintIdOrderByTimestampDesc".equals(method.getName())) {
                        String cid = (String) args[1];
                        return auditDb.stream().filter(a -> a.getConstraintId().equals(cid)).toList();
                    }
                    return null;
                }
        );

        roomRepo = (ClassroomRepository) Proxy.newProxyInstance(ClassroomRepository.class.getClassLoader(), new Class<?>[]{ClassroomRepository.class}, (p, m, a) -> null);
        subjectRepo = (SubjectRepository) Proxy.newProxyInstance(SubjectRepository.class.getClassLoader(), new Class<?>[]{SubjectRepository.class}, (p, m, a) -> null);
        teacherRepo = (TeacherRepository) Proxy.newProxyInstance(TeacherRepository.class.getClassLoader(), new Class<?>[]{TeacherRepository.class}, (p, m, a) -> null);
        slotRepo = (TimeSlotRepository) Proxy.newProxyInstance(TimeSlotRepository.class.getClassLoader(), new Class<?>[]{TimeSlotRepository.class}, (p, m, a) -> null);

        educationService = new EducationService(
                classRepo, roomRepo, subjectRepo, teacherRepo, slotRepo, constraintRepo, auditRepo
        );

        TenantContextHolder.setContext(TenantContext.of(TENANT_1, USER_1, "user1", UserRole.INSTITUTION_ADMIN));
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clearContext();
    }

    @Test
    @DisplayName("Create class strictly binds entity to the active tenant ID")
    void testCreateClass_BindsActiveTenantId() {
        CreateAcademicClassRequest req = new CreateAcademicClassRequest("CSE-5A", 5, "CSE", 45, "2026-2027");

        AcademicClass created = educationService.createClass(req);

        assertNotNull(created);
        assertEquals(TENANT_1, created.getInstitutionId(), "Institution ID must strictly equal active tenant");
        assertEquals("CSE-5A", created.getName());
        assertTrue(classDb.containsKey(created.getId()));
    }

    @Test
    @DisplayName("Proposing a constraint creates audit log with CREATED action")
    void testCreateConstraint_GeneratesAuditLog() {
        CreateConstraintRequest req = new CreateConstraintRequest(
                ConstraintType.TEACHER_UNAVAILABLE, true, TargetEntityType.TEACHER,
                "t-1", Map.of("dayOfWeek", "MONDAY"), "Teacher unavailable on Mondays"
        );

        ConstraintEntity created = educationService.createConstraint(req, USER_1);

        assertNotNull(created);
        assertEquals(ConstraintStatus.PROPOSED, created.getStatus());
        assertEquals(1, auditDb.size());
        ConstraintAuditLog audit = auditDb.getFirst();
        assertEquals(ConstraintAuditAction.CREATED, audit.getAction());
        assertEquals(USER_1, audit.getPerformedByAdminId());
        assertEquals(created.getId(), audit.getConstraintId());
    }

    @Test
    @DisplayName("Confirming a constraint transitions status to CONFIRMED and logs CONFIRMED audit entry")
    void testConfirmConstraint_TransitionsToConfirmedAndLogsAudit() {
        ConstraintEntity entity = new ConstraintEntity(TENANT_1, ConstraintType.ROOM_UNAVAILABLE, true, TargetEntityType.CLASSROOM, "room-1", Map.of());
        entity.setId("c-202");
        entity.setStatus(ConstraintStatus.PROPOSED);
        entity.setVersion(1);
        constraintDb.put("c-202", entity);

        ConstraintEntity confirmed = educationService.confirmConstraint("c-202", "admin-root");

        assertEquals(ConstraintStatus.CONFIRMED, confirmed.getStatus());
        assertEquals("admin-root", confirmed.getReviewedBy());
        assertEquals(2, confirmed.getVersion());

        assertEquals(1, auditDb.size());
        ConstraintAuditLog audit = auditDb.getFirst();
        assertEquals(ConstraintAuditAction.CONFIRMED, audit.getAction());
        assertEquals("admin-root", audit.getPerformedByAdminId());
        assertEquals(1, audit.getVersionBefore());
        assertEquals(2, audit.getVersionAfter());
    }
}
