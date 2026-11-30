package com.niyojana.engine.execution;

import com.niyojana.engine.academic.AcademicCspSolver;
import com.niyojana.engine.academic.IndependentScheduleValidator;
import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.SchedulingDiagnostics;
import com.niyojana.engine.datamgmt.embedded.TimetableTraceability;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import com.niyojana.engine.datamgmt.enums.FailureCategory;
import com.niyojana.engine.datamgmt.enums.JobState;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import com.niyojana.engine.datamgmt.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Engine 3: Scheduling Execution and Resource Coordination Service
 * 
 * Manages async execution, distributed lock acquisition, immutable constraint snapshots,
 * CSP execution, and independent validation audit gates.
 */
@Service
public class SchedulingExecutionService {

    private static final Logger log = LoggerFactory.getLogger(SchedulingExecutionService.class);

    private final SchedulingJobRepository jobRepository;
    private final TimetableRepository timetableRepository;
    private final AcademicClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final ClassroomRepository classroomRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PointInTimeConstraintSnapshotGenerator snapshotGenerator;
    private final TimeSlotDistributedLockService lockService;
    private final AcademicCspSolver cspSolver;
    private final IndependentScheduleValidator scheduleValidator;
    private final TaskExecutor taskExecutor;

    public SchedulingExecutionService(
            SchedulingJobRepository jobRepository,
            TimetableRepository timetableRepository,
            AcademicClassRepository classRepository,
            SubjectRepository subjectRepository,
            TeacherRepository teacherRepository,
            ClassroomRepository classroomRepository,
            TimeSlotRepository timeSlotRepository,
            PointInTimeConstraintSnapshotGenerator snapshotGenerator,
            @org.springframework.beans.factory.annotation.Qualifier("schedulingScopeLockService") TimeSlotDistributedLockService lockService,
            AcademicCspSolver cspSolver,
            IndependentScheduleValidator scheduleValidator,
            TaskExecutor taskExecutor
    ) {
        this.jobRepository = jobRepository;
        this.timetableRepository = timetableRepository;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.classroomRepository = classroomRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.snapshotGenerator = snapshotGenerator;
        this.lockService = lockService;
        this.cspSolver = cspSolver;
        this.scheduleValidator = scheduleValidator;
        this.taskExecutor = taskExecutor;
    }

    public SchedulingJob submitJob(String institutionId, String academicYear, int semester, String department, Long timeoutSeconds) {
        long effectiveTimeoutMs = (timeoutSeconds != null && timeoutSeconds > 0 ? timeoutSeconds : 30L) * 1000L;

        // 1. Initialize and persist QUEUED job
        SchedulingJob job = new SchedulingJob(institutionId, academicYear, semester, department, null);
        job.setStatus(JobState.QUEUED);
        SchedulingJob savedJob = jobRepository.save(job);

        // 2. Dispatch async execution task on decorated worker pool
        CompletableFuture.runAsync(() -> executeJob(savedJob.getId(), institutionId, academicYear, semester, department, effectiveTimeoutMs), taskExecutor);

        return savedJob;
    }

    public SchedulingJob executeJobSynchronously(String institutionId, String academicYear, int semester, String department, Long timeoutSeconds) {
        long effectiveTimeoutMs = (timeoutSeconds != null && timeoutSeconds > 0 ? timeoutSeconds : 30L) * 1000L;
        SchedulingJob job = new SchedulingJob(institutionId, academicYear, semester, department, null);
        job.setStatus(JobState.QUEUED);
        SchedulingJob savedJob = jobRepository.save(job);
        executeJob(savedJob.getId(), institutionId, academicYear, semester, department, effectiveTimeoutMs);
        return jobRepository.findById(savedJob.getId()).orElse(savedJob);
    }

    private void executeJob(String jobId, String institutionId, String academicYear, int semester, String department, long timeoutMs) {
        Long fencingToken = lockService.tryAcquireLock(institutionId, academicYear, semester, department, jobId);
        if (fencingToken == null) {
            log.warn("Job {}: Failed to acquire distributed lock on scope {}:{}:{}:{}", jobId, institutionId, academicYear, semester, department);
            jobRepository.findByInstitutionIdAndId(institutionId, jobId).ifPresent(job -> {
                job.setStatus(JobState.FAILED_VALIDATION);
                SchedulingDiagnostics diag = new SchedulingDiagnostics();
                diag.setFailureCategory(FailureCategory.STATIC_PRECHECK_FAILED);
                diag.setSummary("Concurrent scheduling job is already running for this academic scope.");
                job.setDiagnostics(diag);
                job.setCompletedAt(Instant.now());
                jobRepository.save(job);
            });
            return;
        }

        Instant startTime = Instant.now();
        try {
            // Update state to RUNNING
            SchedulingJob job = jobRepository.findByInstitutionIdAndId(institutionId, jobId).orElse(null);
            if (job == null) {
                log.error("Job {} not found in repository for institution {}", jobId, institutionId);
                return;
            }

            job.setStatus(JobState.RUNNING);
            job.setStartedAt(startTime);

            // Generate immutable point-in-time constraint snapshot
            ConstraintSnapshot snapshot = snapshotGenerator.generateSnapshot(institutionId);
            job.setConstraintSnapshot(snapshot);
            jobRepository.save(job);

            // Load resources for this institution
            List<AcademicClass> classes = classRepository.findByInstitutionId(institutionId).stream()
                    .filter(c -> c.isActive() && c.getSemester() == semester
                            && (c.getDepartment() == null || c.getDepartment().equalsIgnoreCase(department))
                            && (c.getAcademicYear() == null || c.getAcademicYear().equalsIgnoreCase(academicYear)))
                    .toList();

            List<Subject> subjects = subjectRepository.findByInstitutionId(institutionId).stream()
                    .filter(Subject::isActive)
                    .toList();

            List<Teacher> teachers = teacherRepository.findByInstitutionId(institutionId).stream()
                    .filter(Teacher::isActive)
                    .toList();

            List<Classroom> classrooms = classroomRepository.findByInstitutionId(institutionId).stream()
                    .filter(Classroom::isActive)
                    .toList();

            List<TimeSlot> timeSlots = timeSlotRepository.findByInstitutionId(institutionId);

            // Run CSP Solver
            AcademicCspSolver.SolverResult solverResult = cspSolver.solve(
                    classes, subjects, teachers, classrooms, timeSlots, snapshot, timeoutMs
            );

            Instant endTime = Instant.now();
            long durationMs = endTime.toEpochMilli() - startTime.toEpochMilli();
            job.setExecutionDurationMs(durationMs);
            job.setCompletedAt(endTime);

            if (!solverResult.success()) {
                job.setStatus(solverResult.diagnostics().getFailureCategory() == FailureCategory.TIMEOUT_BUDGET_EXHAUSTED
                        ? JobState.TIMED_OUT
                        : JobState.FAILED_VALIDATION);
                job.setDiagnostics(solverResult.diagnostics());
                jobRepository.save(job);
                return;
            }

            // Independent Post-Generation Schedule Validation Audit Gate
            Map<String, AcademicClass> classMap = classes.stream().collect(Collectors.toMap(AcademicClass::getId, Function.identity(), (a, b) -> a));
            Map<String, Subject> subjectMap = subjects.stream().collect(Collectors.toMap(Subject::getId, Function.identity(), (a, b) -> a));
            Map<String, Teacher> teacherMap = teachers.stream().collect(Collectors.toMap(Teacher::getId, Function.identity(), (a, b) -> a));
            Map<String, Classroom> classroomMap = classrooms.stream().collect(Collectors.toMap(Classroom::getId, Function.identity(), (a, b) -> a));
            Map<String, TimeSlot> timeSlotMap = timeSlots.stream().collect(Collectors.toMap(TimeSlot::getId, Function.identity(), (a, b) -> a));

            ValidationReport validationReport = scheduleValidator.validate(
                    solverResult.entries(), classMap, subjectMap, teacherMap, classroomMap, timeSlotMap, snapshot
            );

            if (!validationReport.isPassed()) {
                job.setStatus(JobState.FAILED_VALIDATION);
                SchedulingDiagnostics diag = solverResult.diagnostics();
                diag.setFailureCategory(FailureCategory.VALIDATION_FAILED);
                diag.setSummary("Post-generation validation audit rejected schedule with "
                        + validationReport.getTotalViolationsCount() + " constraint violations.");
                job.setDiagnostics(diag);
                jobRepository.save(job);
                return;
            }

            // Success: Create candidate Timetable in DRAFT status
            Timetable timetable = new Timetable(institutionId, academicYear, semester, department, jobId);
            timetable.setStatus(TimetableStatus.DRAFT);
            timetable.setEntries(solverResult.entries());
            timetable.setValidationReport(validationReport);

            List<Map<String, Object>> revisions = snapshot.getItems().stream()
                    .map(item -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("constraintId", item.getConstraintId() != null ? item.getConstraintId() : "");
                        map.put("version", item.getVersion());
                        map.put("type", item.getType() != null ? item.getType().name() : "");
                        return map;
                    })
                    .toList();

            TimetableTraceability traceability = new TimetableTraceability(
                    startTime, endTime, durationMs, snapshot.getTotalRulesCount(), revisions
            );
            timetable.setTraceability(traceability);

            Timetable savedTimetable = timetableRepository.save(timetable);

            job.setStatus(JobState.COMPLETED);
            job.setCandidateTimetableId(savedTimetable.getId());
            job.setDiagnostics(solverResult.diagnostics());
            jobRepository.save(job);

            log.info("Job {} completed successfully in {}ms. Candidate timetable: {}", jobId, durationMs, savedTimetable.getId());

        } catch (Exception e) {
            log.error("Unhandled exception during scheduling job execution for job {}", jobId, e);
            jobRepository.findByInstitutionIdAndId(institutionId, jobId).ifPresent(j -> {
                j.setStatus(JobState.FAILED_VALIDATION);
                SchedulingDiagnostics diag = new SchedulingDiagnostics();
                diag.setFailureCategory(FailureCategory.DOMAIN_WIPEOUT);
                diag.setSummary("Execution error: " + e.getMessage());
                j.setDiagnostics(diag);
                j.setCompletedAt(Instant.now());
                jobRepository.save(j);
            });
        } finally {
            lockService.releaseLock(institutionId, academicYear, semester, department, jobId);
        }
    }

    public Optional<SchedulingJob> getJob(String institutionId, String jobId) {
        return jobRepository.findByInstitutionIdAndId(institutionId, jobId);
    }

    public List<SchedulingJob> listJobs(String institutionId) {
        return jobRepository.findByInstitutionIdOrderByQueuedAtDesc(institutionId);
    }
}
