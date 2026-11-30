package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.SchedulingJob;
import com.niyojana.engine.datamgmt.document.Timetable;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import com.niyojana.engine.workflow.dto.education.GenerateTimetableRequest;
import com.niyojana.engine.workflow.service.TimetableService;
import com.niyojana.security.principal.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/timetables")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<SchedulingJob> generateTimetable(@Valid @RequestBody GenerateTimetableRequest request) {
        SchedulingJob job = timetableService.generateTimetable(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @GetMapping("/jobs/{jobId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<SchedulingJob> getJobStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(timetableService.getJobStatus(jobId));
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<List<SchedulingJob>> listJobs() {
        return ResponseEntity.ok(timetableService.listJobs());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<Timetable> getTimetableById(@PathVariable String id) {
        return ResponseEntity.ok(timetableService.getTimetableById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<Timetable>> listTimetables(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) TimetableStatus status) {
        return ResponseEntity.ok(timetableService.listTimetables(academicYear, department, semester, status));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Timetable> publishTimetable(
            @PathVariable String id,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        String adminUserId = principal != null ? principal.getId() : "ADMIN";
        return ResponseEntity.ok(timetableService.publishTimetable(id, adminUserId));
    }
}
