package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.enums.ConstraintAuditAction;
import com.niyojana.engine.datamgmt.enums.ConstraintStatus;
import com.niyojana.engine.datamgmt.repository.*;
import com.niyojana.engine.workflow.dto.education.*;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class EducationService {

    private final AcademicClassRepository academicClassRepository;
    private final ClassroomRepository classroomRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final ConstraintEntityRepository constraintRepository;
    private final ConstraintAuditLogRepository auditLogRepository;

    public EducationService(AcademicClassRepository academicClassRepository,
                            ClassroomRepository classroomRepository,
                            SubjectRepository subjectRepository,
                            TeacherRepository teacherRepository,
                            TimeSlotRepository timeSlotRepository,
                            ConstraintEntityRepository constraintRepository,
                            ConstraintAuditLogRepository auditLogRepository) {
        this.academicClassRepository = academicClassRepository;
        this.classroomRepository = classroomRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.constraintRepository = constraintRepository;
        this.auditLogRepository = auditLogRepository;
    }

    private String requireActiveTenantId() {
        String tenantId = TenantContextHolder.getActiveTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw new TenantAccessDeniedException("Active institution context required. Please select or target an institution.");
        }
        return tenantId;
    }

    // ==========================================
    // Academic Classes
    // ==========================================

    public List<AcademicClass> listClasses() {
        return academicClassRepository.findByInstitutionId(requireActiveTenantId());
    }

    public AcademicClass getClassById(String id) {
        return academicClassRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("AcademicClass not found: " + id));
    }

    public AcademicClass createClass(CreateAcademicClassRequest request) {
        String instId = requireActiveTenantId();
        AcademicClass cls = new AcademicClass(
                instId,
                request.getName(),
                request.getSemester(),
                request.getDepartment(),
                request.getStudentCount(),
                request.getAcademicYear()
        );
        return academicClassRepository.save(cls);
    }

    public AcademicClass updateClass(String id, UpdateAcademicClassRequest request) {
        AcademicClass cls = getClassById(id);
        if (request.getName() != null) cls.setName(request.getName());
        if (request.getSemester() != null) cls.setSemester(request.getSemester());
        if (request.getDepartment() != null) cls.setDepartment(request.getDepartment());
        if (request.getStudentCount() != null) cls.setStudentCount(request.getStudentCount());
        if (request.getAcademicYear() != null) cls.setAcademicYear(request.getAcademicYear());
        if (request.getActive() != null) cls.setActive(request.getActive());
        return academicClassRepository.save(cls);
    }

    public void deleteClass(String id) {
        String instId = requireActiveTenantId();
        if (!academicClassRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("AcademicClass not found: " + id);
        }
        academicClassRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Classrooms
    // ==========================================

    public List<Classroom> listClassrooms() {
        return classroomRepository.findByInstitutionId(requireActiveTenantId());
    }

    public Classroom getClassroomById(String id) {
        return classroomRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("Classroom not found: " + id));
    }

    public Classroom createClassroom(CreateClassroomRequest request) {
        String instId = requireActiveTenantId();
        Classroom room = new Classroom(
                instId,
                request.getRoomNumber(),
                request.getBuilding(),
                request.getCapacity(),
                request.getRoomType()
        );
        return classroomRepository.save(room);
    }

    public Classroom updateClassroom(String id, UpdateClassroomRequest request) {
        Classroom room = getClassroomById(id);
        if (request.getRoomNumber() != null) room.setRoomNumber(request.getRoomNumber());
        if (request.getBuilding() != null) room.setBuilding(request.getBuilding());
        if (request.getCapacity() != null) room.setCapacity(request.getCapacity());
        if (request.getRoomType() != null) room.setRoomType(request.getRoomType());
        if (request.getActive() != null) room.setActive(request.getActive());
        return classroomRepository.save(room);
    }

    public void deleteClassroom(String id) {
        String instId = requireActiveTenantId();
        if (!classroomRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("Classroom not found: " + id);
        }
        classroomRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Subjects
    // ==========================================

    public List<Subject> listSubjects() {
        return subjectRepository.findByInstitutionId(requireActiveTenantId());
    }

    public Subject getSubjectById(String id) {
        return subjectRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("Subject not found: " + id));
    }

    public Subject createSubject(CreateSubjectRequest request) {
        String instId = requireActiveTenantId();
        Subject sub = new Subject(
                instId,
                request.getCode(),
                request.getName(),
                request.getCredits(),
                request.getType(),
                request.getWeeklyPeriods()
        );
        sub.setRequiresConsecutive(request.isRequiresConsecutive());
        return subjectRepository.save(sub);
    }

    public Subject updateSubject(String id, UpdateSubjectRequest request) {
        Subject sub = getSubjectById(id);
        if (request.getCode() != null) sub.setCode(request.getCode());
        if (request.getName() != null) sub.setName(request.getName());
        if (request.getCredits() != null) sub.setCredits(request.getCredits());
        if (request.getType() != null) sub.setType(request.getType());
        if (request.getWeeklyPeriods() != null) sub.setWeeklyPeriods(request.getWeeklyPeriods());
        if (request.getRequiresConsecutive() != null) sub.setRequiresConsecutive(request.getRequiresConsecutive());
        if (request.getActive() != null) sub.setActive(request.getActive());
        return subjectRepository.save(sub);
    }

    public void deleteSubject(String id) {
        String instId = requireActiveTenantId();
        if (!subjectRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("Subject not found: " + id);
        }
        subjectRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Teachers
    // ==========================================

    public List<Teacher> listTeachers() {
        return teacherRepository.findByInstitutionId(requireActiveTenantId());
    }

    public Teacher getTeacherById(String id) {
        return teacherRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("Teacher not found: " + id));
    }

    public Teacher createTeacher(CreateTeacherRequest request) {
        String instId = requireActiveTenantId();
        Teacher teacher = new Teacher(
                instId,
                request.getEmployeeCode(),
                request.getFullName(),
                request.getDepartment(),
                request.getEmail()
        );
        teacher.setMaxWeeklyHours(request.getMaxWeeklyHours());
        teacher.setMaxDailyHours(request.getMaxDailyHours());
        teacher.setQualifiedSubjectIds(request.getQualifiedSubjectIds());
        return teacherRepository.save(teacher);
    }

    public Teacher updateTeacher(String id, UpdateTeacherRequest request) {
        Teacher teacher = getTeacherById(id);
        if (request.getEmployeeCode() != null) teacher.setEmployeeCode(request.getEmployeeCode());
        if (request.getFullName() != null) teacher.setFullName(request.getFullName());
        if (request.getDepartment() != null) teacher.setDepartment(request.getDepartment());
        if (request.getEmail() != null) teacher.setEmail(request.getEmail());
        if (request.getMaxWeeklyHours() != null) teacher.setMaxWeeklyHours(request.getMaxWeeklyHours());
        if (request.getMaxDailyHours() != null) teacher.setMaxDailyHours(request.getMaxDailyHours());
        if (request.getQualifiedSubjectIds() != null) teacher.setQualifiedSubjectIds(request.getQualifiedSubjectIds());
        if (request.getActive() != null) teacher.setActive(request.getActive());
        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(String id) {
        String instId = requireActiveTenantId();
        if (!teacherRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("Teacher not found: " + id);
        }
        teacherRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // TimeSlots
    // ==========================================

    public List<TimeSlot> listTimeSlots() {
        return timeSlotRepository.findByInstitutionId(requireActiveTenantId());
    }

    public TimeSlot getTimeSlotById(String id) {
        return timeSlotRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("TimeSlot not found: " + id));
    }

    public TimeSlot createTimeSlot(CreateTimeSlotRequest request) {
        String instId = requireActiveTenantId();
        TimeSlot slot = new TimeSlot();
        slot.setInstitutionId(instId);
        slot.setDayOfWeek(request.getDayOfWeek());
        slot.setPeriodIndex(request.getPeriodIndex());
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setSlotType(request.getSlotType());
        slot.setBreak(request.isBreak());
        slot.setBreakTitle(request.getBreakTitle());
        return timeSlotRepository.save(slot);
    }

    public TimeSlot updateTimeSlot(String id, UpdateTimeSlotRequest request) {
        TimeSlot slot = getTimeSlotById(id);
        if (request.getDayOfWeek() != null) slot.setDayOfWeek(request.getDayOfWeek());
        if (request.getPeriodIndex() != null) slot.setPeriodIndex(request.getPeriodIndex());
        if (request.getStartTime() != null) slot.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) slot.setEndTime(request.getEndTime());
        if (request.getSlotType() != null) slot.setSlotType(request.getSlotType());
        if (request.getBreak() != null) slot.setBreak(request.getBreak());
        if (request.getBreakTitle() != null) slot.setBreakTitle(request.getBreakTitle());
        return timeSlotRepository.save(slot);
    }

    public void deleteTimeSlot(String id) {
        String instId = requireActiveTenantId();
        if (!timeSlotRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("TimeSlot not found: " + id);
        }
        timeSlotRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Constraints & Audit Logs
    // ==========================================

    public List<ConstraintEntity> listConstraints() {
        return constraintRepository.findByInstitutionId(requireActiveTenantId());
    }

    public ConstraintEntity getConstraintById(String id) {
        return constraintRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("Constraint not found: " + id));
    }

    public ConstraintEntity createConstraint(CreateConstraintRequest request, String callerUserId) {
        String instId = requireActiveTenantId();
        ConstraintEntity entity = new ConstraintEntity(
                instId,
                request.getType(),
                request.isMandatory(),
                request.getTargetEntity(),
                request.getTargetId(),
                request.getParameters()
        );
        entity.setNaturalLanguageSource(request.getNaturalLanguageSource());
        entity.setStatus(ConstraintStatus.PROPOSED);
        ConstraintEntity saved = constraintRepository.save(entity);

        // Audit log for creation
        ConstraintAuditLog audit = new ConstraintAuditLog(
                instId,
                saved.getId(),
                ConstraintAuditAction.CREATED,
                0,
                saved.getVersion(),
                Map.of(),
                saved.getParameters(),
                callerUserId != null ? callerUserId : "SYSTEM",
                "Constraint proposed: " + (request.getNaturalLanguageSource() != null ? request.getNaturalLanguageSource() : request.getType().name())
        );
        auditLogRepository.save(audit);

        return saved;
    }

    public ConstraintEntity confirmConstraint(String id, String adminUserId) {
        String instId = requireActiveTenantId();
        ConstraintEntity entity = getConstraintById(id);
        int oldVersion = entity.getVersion();
        Map<String, Object> oldParams = new HashMap<>(entity.getParameters());

        entity.setStatus(ConstraintStatus.CONFIRMED);
        entity.setReviewedBy(adminUserId);
        entity.setReviewedAt(Instant.now());
        entity.setVersion(oldVersion + 1);
        entity.setUpdatedAt(Instant.now());
        ConstraintEntity saved = constraintRepository.save(entity);

        // Audit log
        ConstraintAuditLog audit = new ConstraintAuditLog(
                instId,
                saved.getId(),
                ConstraintAuditAction.CONFIRMED,
                oldVersion,
                saved.getVersion(),
                oldParams,
                saved.getParameters(),
                adminUserId,
                "Constraint confirmed by administrator"
        );
        auditLogRepository.save(audit);

        return saved;
    }

    public ConstraintEntity updateConstraint(String id, UpdateConstraintRequest request, String adminUserId) {
        String instId = requireActiveTenantId();
        ConstraintEntity entity = getConstraintById(id);
        int oldVersion = entity.getVersion();
        Map<String, Object> oldParams = new HashMap<>(entity.getParameters());

        if (request.getParameters() != null) {
            entity.updateParameters(request.getParameters(), adminUserId);
        }
        if (request.getMandatory() != null) entity.setMandatory(request.getMandatory());
        if (request.getStatus() != null) entity.setStatus(request.getStatus());
        if (request.getActive() != null) entity.setActive(request.getActive());
        ConstraintEntity saved = constraintRepository.save(entity);

        // Audit log
        ConstraintAuditAction action = Boolean.FALSE.equals(request.getActive()) 
                ? ConstraintAuditAction.DEACTIVATED 
                : ConstraintAuditAction.MODIFIED;

        ConstraintAuditLog audit = new ConstraintAuditLog(
                instId,
                saved.getId(),
                action,
                oldVersion,
                saved.getVersion(),
                oldParams,
                saved.getParameters(),
                adminUserId,
                request.getReason() != null ? request.getReason() : "Constraint updated"
        );
        auditLogRepository.save(audit);

        return saved;
    }

    public void deleteConstraint(String id, String adminUserId) {
        String instId = requireActiveTenantId();
        ConstraintEntity entity = getConstraintById(id);
        
        ConstraintAuditLog audit = new ConstraintAuditLog(
                instId,
                entity.getId(),
                ConstraintAuditAction.DEACTIVATED,
                entity.getVersion(),
                entity.getVersion() + 1,
                entity.getParameters(),
                Map.of(),
                adminUserId,
                "Constraint deleted"
        );
        auditLogRepository.save(audit);
        constraintRepository.deleteByInstitutionIdAndId(instId, id);
    }

    public List<ConstraintAuditLog> getAuditLogsForConstraint(String constraintId) {
        return auditLogRepository.findByInstitutionIdAndConstraintIdOrderByTimestampDesc(requireActiveTenantId(), constraintId);
    }
}
