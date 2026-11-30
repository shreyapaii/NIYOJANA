package com.niyojana;

import com.niyojana.engine.academic.AcademicCspSolver;
import com.niyojana.engine.academic.IndependentScheduleValidator;
import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshotItem;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import com.niyojana.engine.datamgmt.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stage 5.1 & 5.2: CSP Academic Timetable Solver & Independent Validator Tests
 */
class AcademicCspSolverTests {

    private AcademicCspSolver solver;
    private IndependentScheduleValidator validator;

    private static final String INST_ID = "INST_CSE_TEST";

    @BeforeEach
    void setUp() {
        solver = new AcademicCspSolver();
        validator = new IndependentScheduleValidator();
    }

    @Test
    @DisplayName("CSP Solver finds valid schedule for solvable multi-class, multi-subject scenario")
    void testCspSolver_SolvableProblem_ReturnsSuccessWithEntries() {
        // Setup Classes
        AcademicClass cls1 = new AcademicClass(INST_ID, "CSE-5A", 5, "CSE", 40, "2026-2027");
        cls1.setId("cls-1");
        AcademicClass cls2 = new AcademicClass(INST_ID, "CSE-5B", 5, "CSE", 35, "2026-2027");
        cls2.setId("cls-2");
        List<AcademicClass> classes = List.of(cls1, cls2);

        // Setup Subjects
        Subject sub1 = new Subject(INST_ID, "CS501", "Algorithms", 4, SubjectType.THEORY, 2);
        sub1.setId("sub-1");
        Subject sub2 = new Subject(INST_ID, "CS502", "Operating Systems", 4, SubjectType.THEORY, 2);
        sub2.setId("sub-2");
        List<Subject> subjects = List.of(sub1, sub2);

        // Setup Teachers
        Teacher t1 = new Teacher(INST_ID, "T01", "Dr. Rao", "CSE", "rao@test.edu");
        t1.setId("t-1");
        t1.setQualifiedSubjectIds(List.of("sub-1"));
        t1.setMaxDailyHours(4);

        Teacher t2 = new Teacher(INST_ID, "T02", "Prof. Sharma", "CSE", "sharma@test.edu");
        t2.setId("t-2");
        t2.setQualifiedSubjectIds(List.of("sub-2"));
        t2.setMaxDailyHours(4);

        List<Teacher> teachers = List.of(t1, t2);

        // Setup Classrooms
        Classroom r1 = new Classroom(INST_ID, "LH-101", "Main Block", 60, RoomType.LECTURE_HALL);
        r1.setId("room-1");
        Classroom r2 = new Classroom(INST_ID, "LH-102", "Main Block", 50, RoomType.LECTURE_HALL);
        r2.setId("room-2");
        List<Classroom> classrooms = List.of(r1, r2);

        // Setup TimeSlots (Monday Period 1 to 4, Tuesday Period 1 to 4)
        List<TimeSlot> slots = new ArrayList<>();
        int slotSeq = 1;
        for (DayOfWeek day : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)) {
            for (int p = 1; p <= 4; p++) {
                TimeSlot s = TimeSlot.createAcademicPeriod(INST_ID, day, p, "0" + (8 + p) + ":00", "0" + (9 + p) + ":00");
                s.setId("slot-" + (slotSeq++));
                slots.add(s);
            }
        }
        // Add a break slot
        TimeSlot breakSlot = TimeSlot.createBreakSlot(INST_ID, DayOfWeek.MONDAY, "Morning Tea", "11:00", "11:15");
        breakSlot.setId("slot-break");
        slots.add(breakSlot);

        ConstraintSnapshot emptySnapshot = new ConstraintSnapshot(Instant.now(), List.of());

        // Solve
        AcademicCspSolver.SolverResult result = solver.solve(classes, subjects, teachers, classrooms, slots, emptySnapshot, 10000L);

        assertTrue(result.success(), "Solver must find a valid solution");
        assertNotNull(result.entries());
        // cls1 needs 2 periods sub1 + 2 periods sub2 = 4 entries. cls2 needs 4 entries. Total = 8 entries.
        assertEquals(8, result.entries().size());
        assertEquals(FailureCategory.NONE, result.diagnostics().getFailureCategory());

        // Now run Independent Validator on the generated entries
        Map<String, AcademicClass> classMap = classes.stream().collect(Collectors.toMap(AcademicClass::getId, Function.identity()));
        Map<String, Subject> subjectMap = subjects.stream().collect(Collectors.toMap(Subject::getId, Function.identity()));
        Map<String, Teacher> teacherMap = teachers.stream().collect(Collectors.toMap(Teacher::getId, Function.identity()));
        Map<String, Classroom> classroomMap = classrooms.stream().collect(Collectors.toMap(Classroom::getId, Function.identity()));
        Map<String, TimeSlot> timeSlotMap = slots.stream().collect(Collectors.toMap(TimeSlot::getId, Function.identity()));

        ValidationReport report = validator.validate(result.entries(), classMap, subjectMap, teacherMap, classroomMap, timeSlotMap, emptySnapshot);

        assertTrue(report.isPassed(), "Independent validator must confirm the generated schedule has zero conflicts");
        assertEquals(0, report.getTotalViolationsCount());
        assertEquals(8, report.getEvaluatedSlotsCount());
    }

    @Test
    @DisplayName("CSP Solver fails safely when resources are insufficient (empty classroom list)")
    void testCspSolver_EmptyClassrooms_FailsSafely() {
        AcademicClass cls = new AcademicClass(INST_ID, "CSE-5A", 5, "CSE", 40, "2026-2027");
        cls.setId("cls-1");
        Subject sub = new Subject(INST_ID, "CS501", "Algorithms", 4, SubjectType.THEORY, 2);
        sub.setId("sub-1");
        Teacher t = new Teacher(INST_ID, "T01", "Dr. Rao", "CSE", "rao@test.edu");
        t.setId("t-1");
        t.setQualifiedSubjectIds(List.of("sub-1"));

        TimeSlot s = TimeSlot.createAcademicPeriod(INST_ID, DayOfWeek.MONDAY, 1, "09:00", "10:00");
        s.setId("slot-1");

        ConstraintSnapshot snapshot = new ConstraintSnapshot(Instant.now(), List.of());

        AcademicCspSolver.SolverResult result = solver.solve(
                List.of(cls), List.of(sub), List.of(t), List.of(), List.of(s), snapshot, 5000L
        );

        assertFalse(result.success());
        assertEquals(FailureCategory.STATIC_PRECHECK_FAILED, result.diagnostics().getFailureCategory());
    }

    @Test
    @DisplayName("Independent Validator detects teacher double-booking, room double-booking, and capacity violations")
    void testIndependentValidator_DetectsConflicts() {
        AcademicClass cls1 = new AcademicClass(INST_ID, "CSE-5A", 5, "CSE", 50, "2026-2027");
        cls1.setId("cls-1");
        AcademicClass cls2 = new AcademicClass(INST_ID, "CSE-5B", 5, "CSE", 45, "2026-2027");
        cls2.setId("cls-2");

        Subject sub1 = new Subject(INST_ID, "CS501", "Algorithms", 4, SubjectType.THEORY, 2);
        sub1.setId("sub-1");

        Teacher t1 = new Teacher(INST_ID, "T01", "Dr. Rao", "CSE", "rao@test.edu");
        t1.setId("t-1");
        t1.setQualifiedSubjectIds(List.of("sub-1"));

        // Room capacity only 30, but cls1 has 50 students
        Classroom smallRoom = new Classroom(INST_ID, "LH-101", "Main Block", 30, RoomType.LECTURE_HALL);
        smallRoom.setId("room-1");

        TimeSlot slot1 = TimeSlot.createAcademicPeriod(INST_ID, DayOfWeek.MONDAY, 1, "09:00", "10:00");
        slot1.setId("slot-1");

        // Intentionally create conflicting entries: Teacher t1 double booked at slot1, room-1 double booked at slot1
        com.niyojana.engine.datamgmt.embedded.TimetableEntry entry1 =
                new com.niyojana.engine.datamgmt.embedded.TimetableEntry("cls-1", "sub-1", "t-1", "room-1", "slot-1");
        com.niyojana.engine.datamgmt.embedded.TimetableEntry entry2 =
                new com.niyojana.engine.datamgmt.embedded.TimetableEntry("cls-2", "sub-1", "t-1", "room-1", "slot-1");

        Map<String, AcademicClass> classMap = Map.of("cls-1", cls1, "cls-2", cls2);
        Map<String, Subject> subjectMap = Map.of("sub-1", sub1);
        Map<String, Teacher> teacherMap = Map.of("t-1", t1);
        Map<String, Classroom> classroomMap = Map.of("room-1", smallRoom);
        Map<String, TimeSlot> timeSlotMap = Map.of("slot-1", slot1);

        ValidationReport report = validator.validate(
                List.of(entry1, entry2), classMap, subjectMap, teacherMap, classroomMap, timeSlotMap, null
        );

        assertFalse(report.isPassed(), "Validation must fail due to conflicts");
        assertTrue(report.getTotalViolationsCount() >= 2, "Must report at least teacher conflict, room conflict, and capacity violation");
        assertTrue(report.getConflicts().stream().anyMatch(c -> c.getRuleName().equals("TEACHER_DOUBLE_BOOKING")));
        assertTrue(report.getConflicts().stream().anyMatch(c -> c.getRuleName().equals("ROOM_DOUBLE_BOOKING")));
        assertTrue(report.getConflicts().stream().anyMatch(c -> c.getRuleName().equals("CAPACITY_VIOLATION")));
    }

    @Test
    @DisplayName("CSP Solver respects Point-in-Time Constraint Snapshot (Teacher Unavailability)")
    void testCspSolver_RespectsTeacherUnavailabilitySnapshot() {
        AcademicClass cls = new AcademicClass(INST_ID, "CSE-5A", 5, "CSE", 30, "2026-2027");
        cls.setId("cls-1");
        Subject sub = new Subject(INST_ID, "CS501", "Algorithms", 4, SubjectType.THEORY, 1);
        sub.setId("sub-1");

        Teacher t = new Teacher(INST_ID, "T01", "Dr. Rao", "CSE", "rao@test.edu");
        t.setId("t-1");
        t.setQualifiedSubjectIds(List.of("sub-1"));

        Classroom room = new Classroom(INST_ID, "LH-101", "Main Block", 40, RoomType.LECTURE_HALL);
        room.setId("room-1");

        // Two slots: Monday Period 1 and Tuesday Period 1
        TimeSlot slotMon = TimeSlot.createAcademicPeriod(INST_ID, DayOfWeek.MONDAY, 1, "09:00", "10:00");
        slotMon.setId("slot-mon-1");
        TimeSlot slotTue = TimeSlot.createAcademicPeriod(INST_ID, DayOfWeek.TUESDAY, 1, "09:00", "10:00");
        slotTue.setId("slot-tue-1");

        // Constraint Snapshot: Teacher T01 is UNAVAILABLE on Monday Period 1
        ConstraintSnapshotItem item = new ConstraintSnapshotItem(
                "c-1", 1, ConstraintType.TEACHER_UNAVAILABLE, true, TargetEntityType.TEACHER, "t-1",
                Map.of("dayOfWeek", "MONDAY", "periodIndex", 1)
        );
        ConstraintSnapshot snapshot = new ConstraintSnapshot(Instant.now(), List.of(item));

        AcademicCspSolver.SolverResult result = solver.solve(
                List.of(cls), List.of(sub), List.of(t), List.of(room), List.of(slotMon, slotTue), snapshot, 5000L
        );

        assertTrue(result.success());
        assertEquals(1, result.entries().size());
        // Since Monday is blocked for this teacher, entry MUST be scheduled on Tuesday
        assertEquals("slot-tue-1", result.entries().getFirst().getTimeSlotId(),
                "Solver must schedule teacher on Tuesday because Monday is blocked by snapshot constraint");
    }
}
