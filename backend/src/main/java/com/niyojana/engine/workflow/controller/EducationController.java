package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.dto.education.*;
import com.niyojana.engine.workflow.service.EducationService;
import com.niyojana.security.principal.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/education")
public class EducationController {

    private final EducationService educationService;

    public EducationController(EducationService educationService) {
        this.educationService = educationService;
    }

    // ==========================================
    // Classes
    // ==========================================

    @GetMapping("/classes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<AcademicClass>> listClasses() {
        return ResponseEntity.ok(educationService.listClasses());
    }

    @GetMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<AcademicClass> getClassById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getClassById(id));
    }

    @PostMapping("/classes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<AcademicClass> createClass(@Valid @RequestBody CreateAcademicClassRequest request) {
        AcademicClass created = educationService.createClass(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<AcademicClass> updateClass(@PathVariable String id, @Valid @RequestBody UpdateAcademicClassRequest request) {
        AcademicClass updated = educationService.updateClass(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteClass(@PathVariable String id) {
        educationService.deleteClass(id);
        return ResponseEntity.ok(ApiResponse.success("Class deleted: " + id));
    }

    // ==========================================
    // Classrooms
    // ==========================================

    @GetMapping("/rooms")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<Classroom>> listClassrooms() {
        return ResponseEntity.ok(educationService.listClassrooms());
    }

    @GetMapping("/rooms/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<Classroom> getClassroomById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getClassroomById(id));
    }

    @PostMapping("/rooms")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Classroom> createClassroom(@Valid @RequestBody CreateClassroomRequest request) {
        Classroom created = educationService.createClassroom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/rooms/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Classroom> updateClassroom(@PathVariable String id, @Valid @RequestBody UpdateClassroomRequest request) {
        Classroom updated = educationService.updateClassroom(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/rooms/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteClassroom(@PathVariable String id) {
        educationService.deleteClassroom(id);
        return ResponseEntity.ok(ApiResponse.success("Classroom deleted: " + id));
    }

    // ==========================================
    // Subjects
    // ==========================================

    @GetMapping("/subjects")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<Subject>> listSubjects() {
        return ResponseEntity.ok(educationService.listSubjects());
    }

    @GetMapping("/subjects/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<Subject> getSubjectById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getSubjectById(id));
    }

    @PostMapping("/subjects")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Subject> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        Subject created = educationService.createSubject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/subjects/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Subject> updateSubject(@PathVariable String id, @Valid @RequestBody UpdateSubjectRequest request) {
        Subject updated = educationService.updateSubject(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/subjects/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteSubject(@PathVariable String id) {
        educationService.deleteSubject(id);
        return ResponseEntity.ok(ApiResponse.success("Subject deleted: " + id));
    }

    // ==========================================
    // Teachers
    // ==========================================

    @GetMapping("/teachers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<Teacher>> listTeachers() {
        return ResponseEntity.ok(educationService.listTeachers());
    }

    @GetMapping("/teachers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getTeacherById(id));
    }

    @PostMapping("/teachers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Teacher> createTeacher(@Valid @RequestBody CreateTeacherRequest request) {
        Teacher created = educationService.createTeacher(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/teachers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<Teacher> updateTeacher(@PathVariable String id, @Valid @RequestBody UpdateTeacherRequest request) {
        Teacher updated = educationService.updateTeacher(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/teachers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteTeacher(@PathVariable String id) {
        educationService.deleteTeacher(id);
        return ResponseEntity.ok(ApiResponse.success("Teacher deleted: " + id));
    }

    // ==========================================
    // TimeSlots
    // ==========================================

    @GetMapping("/timeslots")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<TimeSlot>> listTimeSlots() {
        return ResponseEntity.ok(educationService.listTimeSlots());
    }

    @GetMapping("/timeslots/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<TimeSlot> getTimeSlotById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getTimeSlotById(id));
    }

    @PostMapping("/timeslots")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<TimeSlot> createTimeSlot(@Valid @RequestBody CreateTimeSlotRequest request) {
        TimeSlot created = educationService.createTimeSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/timeslots/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<TimeSlot> updateTimeSlot(@PathVariable String id, @Valid @RequestBody UpdateTimeSlotRequest request) {
        TimeSlot updated = educationService.updateTimeSlot(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/timeslots/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteTimeSlot(@PathVariable String id) {
        educationService.deleteTimeSlot(id);
        return ResponseEntity.ok(ApiResponse.success("TimeSlot deleted: " + id));
    }

    // ==========================================
    // Constraints
    // ==========================================

    @GetMapping("/constraints")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<ConstraintEntity>> listConstraints() {
        return ResponseEntity.ok(educationService.listConstraints());
    }

    @GetMapping("/constraints/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<ConstraintEntity> getConstraintById(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getConstraintById(id));
    }

    @PostMapping("/constraints")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER')")
    public ResponseEntity<ConstraintEntity> createConstraint(
            @Valid @RequestBody CreateConstraintRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        String userId = principal != null ? principal.getId() : "SYSTEM";
        ConstraintEntity created = educationService.createConstraint(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/constraints/{id}/confirm")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ConstraintEntity> confirmConstraint(
            @PathVariable String id,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        String userId = principal != null ? principal.getId() : "ADMIN";
        ConstraintEntity confirmed = educationService.confirmConstraint(id, userId);
        return ResponseEntity.ok(confirmed);
    }

    @PutMapping("/constraints/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ConstraintEntity> updateConstraint(
            @PathVariable String id,
            @Valid @RequestBody UpdateConstraintRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        String userId = principal != null ? principal.getId() : "ADMIN";
        ConstraintEntity updated = educationService.updateConstraint(id, request, userId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/constraints/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<ApiResponse> deleteConstraint(
            @PathVariable String id,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        String userId = principal != null ? principal.getId() : "ADMIN";
        educationService.deleteConstraint(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Constraint deleted: " + id));
    }

    @GetMapping("/constraints/{id}/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
    public ResponseEntity<List<ConstraintAuditLog>> getConstraintAuditLogs(@PathVariable String id) {
        return ResponseEntity.ok(educationService.getAuditLogsForConstraint(id));
    }
}
