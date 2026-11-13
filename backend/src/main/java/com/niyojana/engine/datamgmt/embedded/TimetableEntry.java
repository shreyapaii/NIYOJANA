package com.niyojana.engine.datamgmt.embedded;

import jakarta.validation.constraints.NotBlank;

/**
 * A scheduled instructional session within a generated timetable matrix
 */
public class TimetableEntry {

    @NotBlank(message = "academicClassId is mandatory")
    private String academicClassId;

    @NotBlank(message = "subjectId is mandatory")
    private String subjectId;

    @NotBlank(message = "teacherId is mandatory")
    private String teacherId;

    @NotBlank(message = "classroomId is mandatory")
    private String classroomId;

    @NotBlank(message = "timeSlotId is mandatory")
    private String timeSlotId;

    public TimetableEntry() {
    }

    public TimetableEntry(String academicClassId, String subjectId, String teacherId, String classroomId, String timeSlotId) {
        this.academicClassId = academicClassId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.classroomId = classroomId;
        this.timeSlotId = timeSlotId;
    }

    public String getAcademicClassId() {
        return academicClassId;
    }

    public void setAcademicClassId(String academicClassId) {
        this.academicClassId = academicClassId;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(String classroomId) {
        this.classroomId = classroomId;
    }

    public String getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(String timeSlotId) {
        this.timeSlotId = timeSlotId;
    }
}
