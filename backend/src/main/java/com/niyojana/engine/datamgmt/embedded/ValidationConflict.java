package com.niyojana.engine.datamgmt.embedded;

/**
 * An individual conflict detected by the Independent Post-Generation Schedule Validator
 */
public class ValidationConflict {

    private String ruleName;
    private String entityType;
    private String entityId;
    private String timeSlotId;
    private String violationDetails;

    public ValidationConflict() {
    }

    public ValidationConflict(String ruleName, String entityType, String entityId, String timeSlotId, String violationDetails) {
        this.ruleName = ruleName;
        this.entityType = entityType;
        this.entityId = entityId;
        this.timeSlotId = timeSlotId;
        this.violationDetails = violationDetails;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(String timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public String getViolationDetails() {
        return violationDetails;
    }

    public void setViolationDetails(String violationDetails) {
        this.violationDetails = violationDetails;
    }
}
