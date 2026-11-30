package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.SchedulingJob;
import com.niyojana.engine.datamgmt.document.Timetable;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import com.niyojana.engine.datamgmt.repository.TimetableRepository;
import com.niyojana.engine.execution.SchedulingExecutionService;
import com.niyojana.engine.workflow.dto.education.GenerateTimetableRequest;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final SchedulingExecutionService executionService;

    public TimetableService(TimetableRepository timetableRepository, SchedulingExecutionService executionService) {
        this.timetableRepository = timetableRepository;
        this.executionService = executionService;
    }

    private String requireActiveTenantId() {
        String tenantId = TenantContextHolder.getActiveTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw new TenantAccessDeniedException("Active institution context required. Please select or target an institution.");
        }
        return tenantId;
    }

    public SchedulingJob generateTimetable(GenerateTimetableRequest request) {
        String instId = requireActiveTenantId();
        return executionService.submitJob(
                instId,
                request.getAcademicYear(),
                request.getSemester(),
                request.getDepartment(),
                request.getMaxSearchDurationSeconds()
        );
    }

    public SchedulingJob getJobStatus(String jobId) {
        String instId = requireActiveTenantId();
        return executionService.getJob(instId, jobId)
                .orElseThrow(() -> new NoSuchElementException("SchedulingJob not found: " + jobId));
    }

    public List<SchedulingJob> listJobs() {
        String instId = requireActiveTenantId();
        return executionService.listJobs(instId);
    }

    public Timetable getTimetableById(String id) {
        String instId = requireActiveTenantId();
        return timetableRepository.findByInstitutionIdAndId(instId, id)
                .orElseThrow(() -> new NoSuchElementException("Timetable not found: " + id));
    }

    public List<Timetable> listTimetables(String academicYear, String department, Integer semester, TimetableStatus status) {
        String instId = requireActiveTenantId();
        if (status != null) {
            return timetableRepository.findByInstitutionIdAndStatus(instId, status);
        }
        if (academicYear != null && department != null && semester != null) {
            return timetableRepository.findByInstitutionIdAndAcademicYearAndDepartmentAndSemester(instId, academicYear, department, semester);
        }
        return timetableRepository.findByInstitutionId(instId);
    }

    public Timetable publishTimetable(String timetableId, String adminUserId) {
        String instId = requireActiveTenantId();
        Timetable timetable = getTimetableById(timetableId);

        // Explicit security/business rule: cannot publish unvalidated timetable
        if (timetable.getValidationReport() == null || !timetable.getValidationReport().isPassed()) {
            throw new IllegalStateException("Cannot publish an unvalidated or failed timetable. Post-generation validation audit is required.");
        }

        timetable.setStatus(TimetableStatus.PUBLISHED);
        timetable.setPublishedBy(adminUserId != null ? adminUserId : "ADMIN");
        timetable.setPublishedAt(Instant.now());
        return timetableRepository.save(timetable);
    }
}
