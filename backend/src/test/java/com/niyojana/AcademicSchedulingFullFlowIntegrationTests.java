package com.niyojana;

import com.niyojana.engine.academic.AcademicCspSolver;
import com.niyojana.engine.academic.IndependentScheduleValidator;
import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import com.niyojana.engine.datamgmt.enums.*;
import com.niyojana.engine.datamgmt.repository.*;
import com.niyojana.engine.execution.PointInTimeConstraintSnapshotGenerator;
import com.niyojana.engine.execution.SchedulingExecutionService;
import com.niyojana.engine.execution.TimeSlotDistributedLockService;
import com.niyojana.engine.workflow.dto.education.CreateAcademicClassRequest;
import com.niyojana.engine.workflow.dto.education.CreateClassroomRequest;
import com.niyojana.engine.workflow.dto.education.CreateSubjectRequest;
import com.niyojana.engine.workflow.dto.education.CreateTeacherRequest;
import com.niyojana.engine.workflow.service.EducationService;
import com.niyojana.engine.workflow.service.TimetableService;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.SyncTaskExecutor;

import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Audit Step 3: Complete Academic Scheduling Flow Integration Test
 * 
 * Verifies steps 1 through 9 sequentially:
 * 1. Resource Creation
 * 2. Constraint Configuration
 * 3. Timetable Generation Trigger
 * 4. CSP Solver Execution
 * 5. Independent Schedule Validation Audit
 * 6. Candidate Saved as DRAFT
 * 7. Rejection of Invalid Schedules
 * 8. Publishing Only Validated Schedules
 * 9. Published Timetable Retrieval
 */
class AcademicSchedulingFullFlowIntegrationTests {

    private AcademicClassRepository classRepo;
    private ClassroomRepository roomRepo;
    private SubjectRepository subjectRepo;
    private TeacherRepository teacherRepo;
    private TimeSlotRepository slotRepo;
    private ConstraintEntityRepository constraintRepo;
    private ConstraintAuditLogRepository auditRepo;
    private SchedulingJobRepository jobRepo;
    private TimetableRepository timetableRepo;

    private EducationService educationService;
    private SchedulingExecutionService executionService;
    private TimetableService timetableService;

    private final Map<String, AcademicClass> classDb = new HashMap<>();
    private final Map<String, Classroom> roomDb = new HashMap<>();
    private final Map<String, Subject> subjectDb = new HashMap<>();
    private final Map<String, Teacher> teacherDb = new HashMap<>();
    private final Map<String, TimeSlot> slotDb = new HashMap<>();
    private final Map<String, ConstraintEntity> constraintDb = new HashMap<>();
    private final Map<String, SchedulingJob> jobDb = new HashMap<>();
    private final Map<String, Timetable> timetableDb = new HashMap<>();

    private static final String TENANT_ID = "INST_CSE_AUDIT";
    private static final String ADMIN_ID = "admin-root-01";

    @BeforeEach
    void setUp() {
        classDb.clear();
        roomDb.clear();
        subjectDb.clear();
        teacherDb.clear();
        slotDb.clear();
        constraintDb.clear();
        jobDb.clear();
        timetableDb.clear();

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

        roomRepo = (ClassroomRepository) Proxy.newProxyInstance(
                ClassroomRepository.class.getClassLoader(),
                new Class<?>[]{ClassroomRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        Classroom r = (Classroom) args[0];
                        if (r.getId() == null) r.setId("room-" + UUID.randomUUID());
                        roomDb.put(r.getId(), r);
                        return r;
                    } else if ("findByInstitutionId".equals(method.getName())) {
                        return roomDb.values().stream().filter(r -> r.getInstitutionId().equals(args[0])).toList();
                    }
                    return null;
                }
        );

        subjectRepo = (SubjectRepository) Proxy.newProxyInstance(
                SubjectRepository.class.getClassLoader(),
                new Class<?>[]{SubjectRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        Subject s = (Subject) args[0];
                        if (s.getId() == null) s.setId("sub-" + UUID.randomUUID());
                        subjectDb.put(s.getId(), s);
                        return s;
                    } else if ("findByInstitutionId".equals(method.getName())) {
                        return subjectDb.values().stream().filter(s -> s.getInstitutionId().equals(args[0])).toList();
                    }
                    return null;
                }
        );

        teacherRepo = (TeacherRepository) Proxy.newProxyInstance(
                TeacherRepository.class.getClassLoader(),
                new Class<?>[]{TeacherRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        Teacher t = (Teacher) args[0];
                        if (t.getId() == null) t.setId("t-" + UUID.randomUUID());
                        teacherDb.put(t.getId(), t);
                        return t;
                    } else if ("findByInstitutionId".equals(method.getName())) {
                        return teacherDb.values().stream().filter(t -> t.getInstitutionId().equals(args[0])).toList();
                    }
                    return null;
                }
        );

        slotRepo = (TimeSlotRepository) Proxy.newProxyInstance(
                TimeSlotRepository.class.getClassLoader(),
                new Class<?>[]{TimeSlotRepository.class},
                (proxy, method, args) -> {
                    if ("findByInstitutionId".equals(method.getName())) {
                        return slotDb.values().stream().filter(s -> s.getInstitutionId().equals(args[0])).toList();
                    }
                    return null;
                }
        );

        constraintRepo = (ConstraintEntityRepository) Proxy.newProxyInstance(
                ConstraintEntityRepository.class.getClassLoader(),
                new Class<?>[]{ConstraintEntityRepository.class},
                (proxy, method, args) -> {
                    if ("findByInstitutionIdAndStatusAndActiveTrue".equals(method.getName())) {
                        return constraintDb.values().stream().filter(c -> c.getInstitutionId().equals(args[0]) && c.isActive()).toList();
                    }
                    return null;
                }
        );

        auditRepo = (ConstraintAuditLogRepository) Proxy.newProxyInstance(
                ConstraintAuditLogRepository.class.getClassLoader(),
                new Class<?>[]{ConstraintAuditLogRepository.class},
                (p, m, a) -> null
        );

        jobRepo = (SchedulingJobRepository) Proxy.newProxyInstance(
                SchedulingJobRepository.class.getClassLoader(),
                new Class<?>[]{SchedulingJobRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        SchedulingJob j = (SchedulingJob) args[0];
                        if (j.getId() == null) j.setId("job-" + UUID.randomUUID());
                        jobDb.put(j.getId(), j);
                        return j;
                    } else if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String id = (String) args[1];
                        return Optional.ofNullable(jobDb.get(id));
                    } else if ("findById".equals(method.getName())) {
                        return Optional.ofNullable(jobDb.get(args[0]));
                    }
                    return null;
                }
        );

        timetableRepo = (TimetableRepository) Proxy.newProxyInstance(
                TimetableRepository.class.getClassLoader(),
                new Class<?>[]{TimetableRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        Timetable tt = (Timetable) args[0];
                        if (tt.getId() == null) tt.setId("tt-" + UUID.randomUUID());
                        timetableDb.put(tt.getId(), tt);
                        return tt;
                    } else if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String id = (String) args[1];
                        return Optional.ofNullable(timetableDb.get(id));
                    }
                    return null;
                }
        );

        educationService = new EducationService(classRepo, roomRepo, subjectRepo, teacherRepo, slotRepo, constraintRepo, auditRepo);

        PointInTimeConstraintSnapshotGenerator snapshotGenerator = new PointInTimeConstraintSnapshotGenerator(constraintRepo);
        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService();
        AcademicCspSolver cspSolver = new AcademicCspSolver();
        IndependentScheduleValidator validator = new IndependentScheduleValidator();

        executionService = new SchedulingExecutionService(
                jobRepo, timetableRepo, classRepo, subjectRepo, teacherRepo, roomRepo, slotRepo,
                snapshotGenerator, lockService, cspSolver, validator, new SyncTaskExecutor()
        );

        timetableService = new TimetableService(timetableRepo, executionService);

        TenantContextHolder.setContext(TenantContext.of(TENANT_ID, ADMIN_ID, "adminRoot", UserRole.INSTITUTION_ADMIN));
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clearContext();
    }

    @Test
    @DisplayName("Complete 9-Step End-to-End Academic Scheduling Flow")
    void testCompleteAcademicSchedulingFlow() {
        // Step 1: Create Academic Resources
        AcademicClass cls = educationService.createClass(new CreateAcademicClassRequest("CSE-5A", 5, "CSE", 40, "2026-2027"));
        assertNotNull(cls.getId());

        Subject sub1 = educationService.createSubject(new CreateSubjectRequest("CS501", "DAA", 4, SubjectType.THEORY, 2, false));
        Subject sub2 = educationService.createSubject(new CreateSubjectRequest("CS502", "OS", 4, SubjectType.THEORY, 2, false));

        Teacher t1 = educationService.createTeacher(new CreateTeacherRequest("T01", "Dr. Rao", "CSE", "rao@test.edu", 20, 4, List.of(sub1.getId())));
        Teacher t2 = educationService.createTeacher(new CreateTeacherRequest("T02", "Prof. Sharma", "CSE", "sharma@test.edu", 20, 4, List.of(sub2.getId())));

        Classroom room1 = educationService.createClassroom(new CreateClassroomRequest("LH-201", "Main", 60, RoomType.LECTURE_HALL));
        Classroom room2 = educationService.createClassroom(new CreateClassroomRequest("LH-202", "Main", 50, RoomType.LECTURE_HALL));

        // Time slots: Mon & Tue periods 1-4 + Break slot
        int seq = 1;
        for (DayOfWeek day : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)) {
            for (int p = 1; p <= 4; p++) {
                TimeSlot s = TimeSlot.createAcademicPeriod(TENANT_ID, day, p, "0" + (8 + p) + ":00", "0" + (9 + p) + ":00");
                s.setId("slot-" + (seq++));
                slotDb.put(s.getId(), s);
            }
        }
        TimeSlot breakSlot = TimeSlot.createBreakSlot(TENANT_ID, DayOfWeek.MONDAY, "Morning Interval", "11:00", "11:15");
        breakSlot.setId("slot-break");
        slotDb.put(breakSlot.getId(), breakSlot);

        // Step 2: Configure Constraints (Confirmed teacher preference / unavailability)
        ConstraintEntity constraint = new ConstraintEntity(
                TENANT_ID, ConstraintType.TEACHER_UNAVAILABLE, true, TargetEntityType.TEACHER, t1.getId(),
                Map.of("dayOfWeek", "MONDAY", "periodIndex", 1)
        );
        constraint.setId("c-1");
        constraint.setStatus(ConstraintStatus.CONFIRMED);
        constraintDb.put("c-1", constraint);

        // Step 3 & 4: Trigger Timetable Generation & Execute CSP Solver
        SchedulingJob job = executionService.executeJobSynchronously(TENANT_ID, "2026-2027", 5, "CSE", 30L);

        // Assert CSP solver succeeded
        assertEquals(JobState.COMPLETED, job.getStatus());
        assertNotNull(job.getCandidateTimetableId(), "Completed job must link to candidate timetable ID");
        assertNotNull(job.getDiagnostics());
        assertEquals(FailureCategory.NONE, job.getDiagnostics().getFailureCategory());

        // Step 5 & 6: Independent Validation & Candidate Saved as DRAFT
        Timetable draftTimetable = timetableService.getTimetableById(job.getCandidateTimetableId());
        assertNotNull(draftTimetable);
        assertEquals(TimetableStatus.DRAFT, draftTimetable.getStatus(), "Generated timetable must strictly start as DRAFT");
        assertNotNull(draftTimetable.getValidationReport());
        assertTrue(draftTimetable.getValidationReport().isPassed(), "Validation report must indicate PASSED audit");
        assertEquals(0, draftTimetable.getValidationReport().getTotalViolationsCount());
        // 2 periods sub1 + 2 periods sub2 = 4 entries
        assertEquals(4, draftTimetable.getEntries().size());

        // Verify hard constraint was respected: T1 never scheduled on Monday Period 1
        TimeSlot monP1 = slotDb.values().stream()
                .filter(s -> s.getDayOfWeek() == DayOfWeek.MONDAY && Objects.equals(s.getPeriodIndex(), 1))
                .findFirst().orElseThrow();
        boolean t1OnMonP1 = draftTimetable.getEntries().stream()
                .anyMatch(e -> e.getTimeSlotId().equals(monP1.getId()) && e.getTeacherId().equals(t1.getId()));
        assertFalse(t1OnMonP1, "Solver must respect teacher unavailability on Monday Period 1");

        // Verify break slot was never assigned
        boolean breakAssigned = draftTimetable.getEntries().stream()
                .anyMatch(e -> e.getTimeSlotId().equals("slot-break"));
        assertFalse(breakAssigned, "Solver must never assign instruction to a break interval");

        // Step 7: Reject Invalid Schedule from Publishing
        Timetable fakeInvalid = new Timetable(TENANT_ID, "2026-2027", 5, "CSE", "job-fake");
        fakeInvalid.setId("tt-invalid");
        fakeInvalid.setValidationReport(new ValidationReport(false, 5, List.of(
                new com.niyojana.engine.datamgmt.embedded.ValidationConflict("DOUBLE_BOOKING", "T", "1", "s1", "conflict")
        )));
        timetableDb.put("tt-invalid", fakeInvalid);

        IllegalStateException publishEx = assertThrows(IllegalStateException.class, () ->
                timetableService.publishTimetable("tt-invalid", ADMIN_ID)
        );
        assertTrue(publishEx.getMessage().contains("unvalidated or failed timetable"));
        assertEquals(TimetableStatus.DRAFT, fakeInvalid.getStatus(), "Invalid timetable must remain DRAFT");

        // Step 8: Publish Only Validated Schedule
        Timetable published = timetableService.publishTimetable(draftTimetable.getId(), ADMIN_ID);
        assertEquals(TimetableStatus.PUBLISHED, published.getStatus());
        assertEquals(ADMIN_ID, published.getPublishedBy());
        assertNotNull(published.getPublishedAt());

        // Step 9: Retrieve Published Timetable
        Timetable retrieved = timetableService.getTimetableById(draftTimetable.getId());
        assertEquals(TimetableStatus.PUBLISHED, retrieved.getStatus());
        assertEquals(draftTimetable.getId(), retrieved.getId());
        assertEquals(4, retrieved.getEntries().size());
    }
}
