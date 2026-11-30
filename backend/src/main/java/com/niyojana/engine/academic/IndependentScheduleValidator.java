package com.niyojana.engine.academic;

import com.niyojana.engine.datamgmt.document.*;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.TimetableEntry;
import com.niyojana.engine.datamgmt.embedded.ValidationConflict;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Engine 1: Independent Post-Generation Schedule Validator
 * 
 * Performs zero-trust, post-hoc verification on candidate timetable matrices.
 * Evaluates all hard constraints and produces an immutable ValidationReport.
 */
@Component
public class IndependentScheduleValidator {

    public ValidationReport validate(
            List<TimetableEntry> entries,
            Map<String, AcademicClass> classMap,
            Map<String, Subject> subjectMap,
            Map<String, Teacher> teacherMap,
            Map<String, Classroom> classroomMap,
            Map<String, TimeSlot> timeSlotMap,
            ConstraintSnapshot constraintSnapshot
    ) {
        List<ValidationConflict> conflicts = new ArrayList<>();

        if (entries == null || entries.isEmpty()) {
            return new ValidationReport(false, 0, List.of(
                    new ValidationConflict("EMPTY_SCHEDULE", "TIMETABLE", "ALL", "NONE", "Candidate schedule contains 0 entries.")
            ));
        }

        // Tracking sets for double-booking detection
        Set<String> teacherSlotPairs = new HashSet<>();
        Set<String> roomSlotPairs = new HashSet<>();
        Set<String> classSlotPairs = new HashSet<>();

        // Workload tracking: teacherId_dayOfWeek -> count
        Map<String, Integer> teacherDailyHours = new HashMap<>();

        for (TimetableEntry entry : entries) {
            String slotId = entry.getTimeSlotId();
            String teacherId = entry.getTeacherId();
            String roomId = entry.getClassroomId();
            String classId = entry.getAcademicClassId();
            String subjectId = entry.getSubjectId();

            TimeSlot slot = timeSlotMap.get(slotId);
            Teacher teacher = teacherMap.get(teacherId);
            Classroom room = classroomMap.get(roomId);
            AcademicClass cls = classMap.get(classId);
            Subject subject = subjectMap.get(subjectId);

            // 1. Break Period Check
            if (slot != null && slot.isBreak()) {
                conflicts.add(new ValidationConflict(
                        "BREAK_PERIOD_ASSIGNMENT",
                        "TIME_SLOT",
                        slotId,
                        slotId,
                        "Instruction assigned during break period: " + slot.getBreakTitle()
                ));
            }

            // 2. Teacher Double Booking Check
            String teacherSlotKey = teacherId + "_" + slotId;
            if (!teacherSlotPairs.add(teacherSlotKey)) {
                conflicts.add(new ValidationConflict(
                        "TEACHER_DOUBLE_BOOKING",
                        "TEACHER",
                        teacherId,
                        slotId,
                        "Teacher " + (teacher != null ? teacher.getFullName() : teacherId)
                                + " is assigned to multiple classes in time slot " + slotId
                ));
            }

            // 3. Room Double Booking Check
            String roomSlotKey = roomId + "_" + slotId;
            if (!roomSlotPairs.add(roomSlotKey)) {
                conflicts.add(new ValidationConflict(
                        "ROOM_DOUBLE_BOOKING",
                        "CLASSROOM",
                        roomId,
                        slotId,
                        "Classroom " + (room != null ? room.getRoomNumber() : roomId)
                                + " is double-booked in time slot " + slotId
                ));
            }

            // 4. Class Cohort Double Booking Check
            String classSlotKey = classId + "_" + slotId;
            if (!classSlotPairs.add(classSlotKey)) {
                conflicts.add(new ValidationConflict(
                        "CLASS_DOUBLE_BOOKING",
                        "ACADEMIC_CLASS",
                        classId,
                        slotId,
                        "Class " + (cls != null ? cls.getName() : classId)
                                + " is scheduled for multiple subjects in time slot " + slotId
                ));
            }

            // 5. Room Capacity Check
            if (room != null && cls != null && room.getCapacity() < cls.getStudentCount()) {
                conflicts.add(new ValidationConflict(
                        "CAPACITY_VIOLATION",
                        "CLASSROOM",
                        roomId,
                        slotId,
                        "Classroom " + room.getRoomNumber() + " capacity (" + room.getCapacity()
                                + ") is smaller than class " + cls.getName() + " student count (" + cls.getStudentCount() + ")"
                ));
            }

            // 6. Teacher Qualification Check
            if (teacher != null && subject != null && teacher.getQualifiedSubjectIds() != null
                    && !teacher.getQualifiedSubjectIds().isEmpty()
                    && !teacher.getQualifiedSubjectIds().contains(subjectId)) {
                conflicts.add(new ValidationConflict(
                        "UNQUALIFIED_TEACHER",
                        "TEACHER",
                        teacherId,
                        slotId,
                        "Teacher " + teacher.getFullName() + " is not qualified for subject " + subject.getName()
                ));
            }

            // 7. Teacher Daily Workload Check
            if (teacher != null && slot != null && slot.getDayOfWeek() != null) {
                String dayKey = teacherId + "_" + slot.getDayOfWeek().name();
                int currentDaily = teacherDailyHours.getOrDefault(dayKey, 0) + 1;
                teacherDailyHours.put(dayKey, currentDaily);

                int maxDaily = teacher.getMaxDailyHours() > 0 ? teacher.getMaxDailyHours() : 5;
                if (currentDaily > maxDaily) {
                    conflicts.add(new ValidationConflict(
                            "TEACHER_DAILY_HOURS_EXCEEDED",
                            "TEACHER",
                            teacherId,
                            slotId,
                            "Teacher " + teacher.getFullName() + " exceeds max daily limit of "
                                    + maxDaily + " hours on " + slot.getDayOfWeek() + " (current: " + currentDaily + ")"
                    ));
                }
            }
        }

        boolean passed = conflicts.isEmpty();
        return new ValidationReport(passed, entries.size(), conflicts);
    }
}
