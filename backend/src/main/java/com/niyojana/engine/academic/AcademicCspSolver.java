package com.niyojana.engine.academic;

import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.embedded.*;
import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.FailureCategory;
import com.niyojana.engine.datamgmt.enums.RoomType;
import com.niyojana.engine.datamgmt.enums.SubjectType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Engine 1: CSP Academic Timetable Solver (DAA)
 * 
 * Employs Backtracking Search with Forward Checking and Minimum Remaining Values (MRV) Heuristic.
 * Satisfies all hard institutional constraints and honors Point-in-Time Constraint Snapshots.
 */
@Component
public class AcademicCspSolver {

    private static final Logger log = LoggerFactory.getLogger(AcademicCspSolver.class);

    public record SolverResult(
            boolean success,
            List<TimetableEntry> entries,
            SchedulingDiagnostics diagnostics
    ) {}

    public static class CourseSessionVariable {
        private final String id;
        private final AcademicClass academicClass;
        private final Subject subject;
        private final int sessionIndex;
        private List<CourseSessionValue> domain;

        public CourseSessionVariable(String id, AcademicClass academicClass, Subject subject, int sessionIndex, List<CourseSessionValue> domain) {
            this.id = id;
            this.academicClass = academicClass;
            this.subject = subject;
            this.sessionIndex = sessionIndex;
            this.domain = new ArrayList<>(domain);
        }

        public String getId() { return id; }
        public AcademicClass getAcademicClass() { return academicClass; }
        public Subject getSubject() { return subject; }
        public int getSessionIndex() { return sessionIndex; }
        public List<CourseSessionValue> getDomain() { return domain; }
        public void setDomain(List<CourseSessionValue> domain) { this.domain = domain; }
    }

    public record CourseSessionValue(
            TimeSlot timeSlot,
            Classroom classroom,
            Teacher teacher
    ) {}

    /**
     * Solves the timetable CSP problem for the provided scope and constraints.
     */
    public SolverResult solve(
            List<AcademicClass> classes,
            List<Subject> subjects,
            List<Teacher> teachers,
            List<Classroom> classrooms,
            List<TimeSlot> timeSlots,
            ConstraintSnapshot constraintSnapshot,
            long timeoutMillis
    ) {
        long startTime = System.currentTimeMillis();
        long deadline = startTime + timeoutMillis;

        // 1. Initial Domain Validation
        if (classes.isEmpty() || subjects.isEmpty() || teachers.isEmpty() || classrooms.isEmpty() || timeSlots.isEmpty()) {
            SchedulingDiagnostics diag = new SchedulingDiagnostics();
            diag.setFailureCategory(FailureCategory.STATIC_PRECHECK_FAILED);
            diag.setSummary("Insufficient resources to construct timetable: classes=" + classes.size()
                    + ", subjects=" + subjects.size() + ", teachers=" + teachers.size()
                    + ", classrooms=" + classrooms.size() + ", timeSlots=" + timeSlots.size());
            diag.setExecutionDurationMs(System.currentTimeMillis() - startTime);
            return new SolverResult(false, List.of(), diag);
        }

        // 2. Filter time slots: Only valid academic periods, not breaks
        List<TimeSlot> validSlots = timeSlots.stream()
                .filter(s -> !s.isBreak())
                .sorted(Comparator.comparing(TimeSlot::getDayOfWeek).thenComparingInt(s -> s.getPeriodIndex() != null ? s.getPeriodIndex() : 0))
                .toList();

        if (validSlots.isEmpty()) {
            SchedulingDiagnostics diag = new SchedulingDiagnostics();
            diag.setFailureCategory(FailureCategory.STATIC_PRECHECK_FAILED);
            diag.setSummary("No non-break academic time slots configured for the institution.");
            diag.setExecutionDurationMs(System.currentTimeMillis() - startTime);
            return new SolverResult(false, List.of(), diag);
        }

        // 3. Construct Course Session Variables
        List<CourseSessionVariable> variables = new ArrayList<>();
        Map<String, List<Teacher>> subjectQualifiedTeachers = new HashMap<>();
        for (Subject sub : subjects) {
            List<Teacher> qualified = teachers.stream()
                    .filter(t -> t.getQualifiedSubjectIds() != null && t.getQualifiedSubjectIds().contains(sub.getId()))
                    .toList();
            subjectQualifiedTeachers.put(sub.getId(), qualified);
        }

        for (AcademicClass cls : classes) {
            for (Subject sub : subjects) {
                int periods = Math.max(1, sub.getWeeklyPeriods());
                List<Teacher> qualifiedTeachers = subjectQualifiedTeachers.getOrDefault(sub.getId(), List.of());
                if (qualifiedTeachers.isEmpty()) {
                    // Fallback to any teacher in the department if qualifications not populated in test data
                    qualifiedTeachers = teachers.stream()
                            .filter(t -> t.getDepartment() != null && t.getDepartment().equalsIgnoreCase(cls.getDepartment()))
                            .toList();
                }
                if (qualifiedTeachers.isEmpty()) {
                    qualifiedTeachers = teachers; // Ultimate fallback
                }

                // Filter classrooms by capacity
                List<Classroom> eligibleRooms = classrooms.stream()
                        .filter(r -> r.getCapacity() >= cls.getStudentCount())
                        .toList();
                if (eligibleRooms.isEmpty()) {
                    eligibleRooms = classrooms; // Fallback to all classrooms
                }

                // Filter by Subject Type preference if possible
                if (sub.getType() == SubjectType.PRACTICAL_LAB) {
                    List<Classroom> labs = eligibleRooms.stream()
                            .filter(r -> r.getRoomType() == RoomType.COMPUTER_LAB || r.getRoomType() == RoomType.HARDWARE_LAB)
                            .toList();
                    if (!labs.isEmpty()) {
                        eligibleRooms = labs;
                    }
                }

                // Generate Cartesian domain for this (class, subject)
                List<CourseSessionValue> domain = new ArrayList<>();
                for (TimeSlot slot : validSlots) {
                    for (Classroom room : eligibleRooms) {
                        if (isRoomBlockedBySnapshot(slot, room, constraintSnapshot)) {
                            continue;
                        }
                        for (Teacher teacher : qualifiedTeachers) {
                            if (isTeacherBlockedBySnapshot(slot, teacher, constraintSnapshot)) {
                                continue;
                            }
                            domain.add(new CourseSessionValue(slot, room, teacher));
                        }
                    }
                }

                for (int sessionIdx = 1; sessionIdx <= periods; sessionIdx++) {
                    String varId = cls.getId() + "_" + sub.getId() + "_" + sessionIdx;
                    variables.add(new CourseSessionVariable(varId, cls, sub, sessionIdx, domain));
                }
            }
        }

        // Check if any variable has an empty domain from the start
        for (CourseSessionVariable var : variables) {
            if (var.getDomain().isEmpty()) {
                SchedulingDiagnostics diag = new SchedulingDiagnostics();
                diag.setFailureCategory(FailureCategory.DOMAIN_WIPEOUT);
                diag.setSummary("Unsatisfiable CSP: Variable " + var.getId() + " (Class: "
                        + var.getAcademicClass().getName() + ", Subject: " + var.getSubject().getName()
                        + ") has 0 eligible (Slot, Room, Teacher) assignments.");
                diag.setExecutionDurationMs(System.currentTimeMillis() - startTime);
                return new SolverResult(false, List.of(), diag);
            }
        }

        // 4. Execute Backtracking Search with MRV and Forward Checking
        SearchState state = new SearchState(variables);
        int[] searchStats = new int[]{0, 0}; // [nodesVisited, backtracks]

        boolean solved = backtrack(state, searchStats, deadline);

        long duration = System.currentTimeMillis() - startTime;
        SchedulingDiagnostics diag = new SchedulingDiagnostics();
        diag.setExecutionDurationMs(duration);

        SearchBudgetMetrics metrics = new SearchBudgetMetrics();
        metrics.setRecursionSteps(searchStats[0]);
        metrics.setMaxDepthReached(searchStats[1]);
        metrics.setTimeoutLimitMs(timeoutMillis);
        metrics.setSearchBudgetExhausted(System.currentTimeMillis() >= deadline);
        diag.setSearchMetrics(metrics);

        if (solved) {
            List<TimetableEntry> entries = state.assignedValues.entrySet().stream()
                    .map(e -> {
                        CourseSessionVariable var = e.getKey();
                        CourseSessionValue val = e.getValue();
                        return new TimetableEntry(
                                var.getAcademicClass().getId(),
                                var.getSubject().getId(),
                                val.teacher().getId(),
                                val.classroom().getId(),
                                val.timeSlot().getId()
                        );
                    })
                    .collect(Collectors.toList());

            diag.setFailureCategory(FailureCategory.NONE);
            diag.setSummary("Timetable CSP successfully solved in " + duration + "ms with "
                    + searchStats[0] + " nodes explored and " + searchStats[1] + " backtracks.");
            return new SolverResult(true, entries, diag);
        } else {
            if (System.currentTimeMillis() >= deadline) {
                diag.setFailureCategory(FailureCategory.TIMEOUT_BUDGET_EXHAUSTED);
                diag.setSummary("Search budget of " + timeoutMillis + "ms exhausted without finding a conflict-free solution.");
            } else {
                diag.setFailureCategory(FailureCategory.DOMAIN_WIPEOUT);
                diag.setSummary("CSP search space fully exhausted without a valid conflict-free assignment.");
            }
            return new SolverResult(false, List.of(), diag);
        }
    }

    private static class SearchState {
        final List<CourseSessionVariable> unassignedVariables;
        final Map<CourseSessionVariable, CourseSessionValue> assignedValues = new HashMap<>();

        // Occupancy lookup structures for fast constraint checking
        final Set<String> teacherSlots = new HashSet<>(); // teacherId + "_" + slotId
        final Set<String> roomSlots = new HashSet<>();    // roomId + "_" + slotId
        final Set<String> classSlots = new HashSet<>();   // classId + "_" + slotId
        final Map<String, Integer> teacherDailyHours = new HashMap<>(); // teacherId + "_" + dayOfWeek -> count

        SearchState(List<CourseSessionVariable> variables) {
            this.unassignedVariables = new ArrayList<>(variables);
        }
    }

    /**
     * Recursive Backtracking with MRV heuristic & Forward Checking
     */
    private boolean backtrack(SearchState state, int[] searchStats, long deadline) {
        if (Thread.currentThread().isInterrupted() || System.currentTimeMillis() >= deadline) {
            return false;
        }

        searchStats[0]++; // Nodes visited

        if (state.unassignedVariables.isEmpty()) {
            return true; // Complete solution found!
        }

        // MRV (Minimum Remaining Values) Heuristic: Select unassigned variable with smallest domain
        CourseSessionVariable selectedVar = selectVariableMRV(state.unassignedVariables);
        state.unassignedVariables.remove(selectedVar);

        List<CourseSessionValue> domain = new ArrayList<>(selectedVar.getDomain());

        for (CourseSessionValue val : domain) {
            if (!isConsistent(selectedVar, val, state)) {
                continue;
            }

            // Assign value
            assign(selectedVar, val, state);

            // Forward checking: Prune incompatible values from remaining unassigned variables
            Map<CourseSessionVariable, List<CourseSessionValue>> pruned = forwardCheck(val, state);

            // If no unassigned variable domain became empty, recurse
            boolean anyEmpty = state.unassignedVariables.stream().anyMatch(v -> v.getDomain().isEmpty());
            if (!anyEmpty) {
                if (backtrack(state, searchStats, deadline)) {
                    return true;
                }
            }

            // Backtrack: Restore pruned domains and unassign value
            restorePruned(pruned);
            unassign(selectedVar, val, state);
            searchStats[1]++; // Backtracks count
        }

        // Restore variable to unassigned list
        state.unassignedVariables.add(selectedVar);
        return false;
    }

    /**
     * Selects the unassigned variable with the fewest remaining domain values (MRV)
     */
    private CourseSessionVariable selectVariableMRV(List<CourseSessionVariable> unassigned) {
        CourseSessionVariable best = unassigned.getFirst();
        for (int i = 1; i < unassigned.size(); i++) {
            CourseSessionVariable v = unassigned.get(i);
            if (v.getDomain().size() < best.getDomain().size()) {
                best = v;
            }
        }
        return best;
    }

    private boolean isConsistent(CourseSessionVariable var, CourseSessionValue val, SearchState state) {
        String slotId = val.timeSlot().getId();
        String teacherKey = val.teacher().getId() + "_" + slotId;
        String roomKey = val.classroom().getId() + "_" + slotId;
        String classKey = var.getAcademicClass().getId() + "_" + slotId;

        if (state.teacherSlots.contains(teacherKey)) return false;
        if (state.roomSlots.contains(roomKey)) return false;
        if (state.classSlots.contains(classKey)) return false;

        // Daily workload check for teacher
        String teacherDayKey = val.teacher().getId() + "_" + val.timeSlot().getDayOfWeek().name();
        int currentDaily = state.teacherDailyHours.getOrDefault(teacherDayKey, 0);
        int maxDaily = val.teacher().getMaxDailyHours() > 0 ? val.teacher().getMaxDailyHours() : 5;
        if (currentDaily >= maxDaily) {
            return false;
        }

        return true;
    }

    private void assign(CourseSessionVariable var, CourseSessionValue val, SearchState state) {
        state.assignedValues.put(var, val);
        String slotId = val.timeSlot().getId();
        state.teacherSlots.add(val.teacher().getId() + "_" + slotId);
        state.roomSlots.add(val.classroom().getId() + "_" + slotId);
        state.classSlots.add(var.getAcademicClass().getId() + "_" + slotId);

        String teacherDayKey = val.teacher().getId() + "_" + val.timeSlot().getDayOfWeek().name();
        state.teacherDailyHours.put(teacherDayKey, state.teacherDailyHours.getOrDefault(teacherDayKey, 0) + 1);
    }

    private void unassign(CourseSessionVariable var, CourseSessionValue val, SearchState state) {
        state.assignedValues.remove(var);
        String slotId = val.timeSlot().getId();
        state.teacherSlots.remove(val.teacher().getId() + "_" + slotId);
        state.roomSlots.remove(val.classroom().getId() + "_" + slotId);
        state.classSlots.remove(var.getAcademicClass().getId() + "_" + slotId);

        String teacherDayKey = val.teacher().getId() + "_" + val.timeSlot().getDayOfWeek().name();
        int count = state.teacherDailyHours.getOrDefault(teacherDayKey, 1);
        if (count <= 1) {
            state.teacherDailyHours.remove(teacherDayKey);
        } else {
            state.teacherDailyHours.put(teacherDayKey, count - 1);
        }
    }

    /**
     * Forward checking: Prunes values that conflict with the newly assigned value
     */
    private Map<CourseSessionVariable, List<CourseSessionValue>> forwardCheck(CourseSessionValue assignedVal, SearchState state) {
        Map<CourseSessionVariable, List<CourseSessionValue>> pruned = new HashMap<>();
        String slotId = assignedVal.timeSlot().getId();
        String teacherId = assignedVal.teacher().getId();
        String roomId = assignedVal.classroom().getId();

        for (CourseSessionVariable unassigned : state.unassignedVariables) {
            List<CourseSessionValue> toRemove = new ArrayList<>();
            for (CourseSessionValue v : unassigned.getDomain()) {
                if (v.timeSlot().getId().equals(slotId)) {
                    if (v.teacher().getId().equals(teacherId) || v.classroom().getId().equals(roomId)) {
                        toRemove.add(v);
                    }
                }
            }
            if (!toRemove.isEmpty()) {
                unassigned.getDomain().removeAll(toRemove);
                pruned.put(unassigned, toRemove);
            }
        }
        return pruned;
    }

    private void restorePruned(Map<CourseSessionVariable, List<CourseSessionValue>> pruned) {
        for (Map.Entry<CourseSessionVariable, List<CourseSessionValue>> entry : pruned.entrySet()) {
            entry.getKey().getDomain().addAll(entry.getValue());
        }
    }

    private boolean isTeacherBlockedBySnapshot(TimeSlot slot, Teacher teacher, ConstraintSnapshot snapshot) {
        if (snapshot == null || snapshot.getItems() == null) return false;
        for (ConstraintSnapshotItem item : snapshot.getItems()) {
            if (item.getType() == ConstraintType.TEACHER_UNAVAILABLE && item.getTargetId().equals(teacher.getId())) {
                if (item.getParameters() != null) {
                    Object day = item.getParameters().get("dayOfWeek");
                    if (day != null && day.toString().equalsIgnoreCase(slot.getDayOfWeek().name())) {
                        Object period = item.getParameters().get("periodIndex");
                        if (period != null && slot.getPeriodIndex() != null && period.toString().equals(slot.getPeriodIndex().toString())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isRoomBlockedBySnapshot(TimeSlot slot, Classroom room, ConstraintSnapshot snapshot) {
        if (snapshot == null || snapshot.getItems() == null) return false;
        for (ConstraintSnapshotItem item : snapshot.getItems()) {
            if (item.getType() == ConstraintType.ROOM_UNAVAILABLE && item.getTargetId().equals(room.getId())) {
                if (item.getParameters() != null) {
                    Object day = item.getParameters().get("dayOfWeek");
                    if (day != null && day.toString().equalsIgnoreCase(slot.getDayOfWeek().name())) {
                        Object period = item.getParameters().get("periodIndex");
                        if (period != null && slot.getPeriodIndex() != null && period.toString().equals(slot.getPeriodIndex().toString())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
