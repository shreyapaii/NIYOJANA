package com.niyojana.engine.datamgmt.embedded;

/**
 * Category 2: Factual deficit detailing unassigned sessions without unproven causality assertions
 */
public class UnsatisfiedRequirement {

    private String academicClassId;
    private String className;
    private String subjectId;
    private String subjectCode;
    private int requiredWeeklyPeriods;
    private int successfullyScheduledPeriods;
    private int unassignedPeriodsCount;

    public UnsatisfiedRequirement() {
    }

    public UnsatisfiedRequirement(String academicClassId, String className, String subjectId, String subjectCode,
                                  int requiredWeeklyPeriods, int successfullyScheduledPeriods, int unassignedPeriodsCount) {
        this.academicClassId = academicClassId;
        this.className = className;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.requiredWeeklyPeriods = requiredWeeklyPeriods;
        this.successfullyScheduledPeriods = successfullyScheduledPeriods;
        this.unassignedPeriodsCount = unassignedPeriodsCount;
    }

    public String getAcademicClassId() {
        return academicClassId;
    }

    public void setAcademicClassId(String academicClassId) {
        this.academicClassId = academicClassId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public int getRequiredWeeklyPeriods() {
        return requiredWeeklyPeriods;
    }

    public void setRequiredWeeklyPeriods(int requiredWeeklyPeriods) {
        this.requiredWeeklyPeriods = requiredWeeklyPeriods;
    }

    public int getSuccessfullyScheduledPeriods() {
        return successfullyScheduledPeriods;
    }

    public void setSuccessfullyScheduledPeriods(int successfullyScheduledPeriods) {
        this.successfullyScheduledPeriods = successfullyScheduledPeriods;
    }

    public int getUnassignedPeriodsCount() {
        return unassignedPeriodsCount;
    }

    public void setUnassignedPeriodsCount(int unassignedPeriodsCount) {
        this.unassignedPeriodsCount = unassignedPeriodsCount;
    }
}
