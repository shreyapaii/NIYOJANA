package com.niyojana.engine.datamgmt.embedded;

/**
 * Category 1: A proven, direct mathematical collision (e.g., fixed resource clash)
 */
public class ConfirmedConflict {

    private String conflictType;
    private String entityType;
    private String entityId;
    private String timeSlotId;
    private String description;

    public ConfirmedConflict() {
    }

    public ConfirmedConflict(String conflictType, String entityType, String entityId, String timeSlotId, String description) {
        this.conflictType = conflictType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.timeSlotId = timeSlotId;
        this.description = description;
    }

    public String getConflictType() {
        return conflictType;
    }

    public void setConflictType(String conflictType) {
        this.conflictType = conflictType;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
