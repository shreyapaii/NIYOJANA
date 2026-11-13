package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.ConstraintAuditAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

/**
 * Immutable historical audit entry capturing constraint modifications, confirmations, or deactivations
 */
@Document(collection = "constraint_audit_logs")
@CompoundIndexes({
        @CompoundIndex(name = "inst_constraint_time_idx", def = "{'institutionId': 1, 'constraintId': 1, 'timestamp': -1}"),
        @CompoundIndex(name = "inst_audit_time_idx", def = "{'institutionId': 1, 'timestamp': -1}")
})
public class ConstraintAuditLog {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "constraintId is mandatory")
    private String constraintId;

    @NotNull(message = "action is mandatory")
    private ConstraintAuditAction action;

    private int versionBefore;
    private int versionAfter;

    private Map<String, Object> previousState;
    private Map<String, Object> newState;

    @NotBlank(message = "performedByAdminId is mandatory")
    private String performedByAdminId;

    private String reason;

    @CreatedDate
    private Instant timestamp = Instant.now();

    public ConstraintAuditLog() {
    }

    public ConstraintAuditLog(String institutionId, String constraintId, ConstraintAuditAction action,
                              int versionBefore, int versionAfter, Map<String, Object> previousState,
                              Map<String, Object> newState, String performedByAdminId, String reason) {
        this.institutionId = institutionId;
        this.constraintId = constraintId;
        this.action = action;
        this.versionBefore = versionBefore;
        this.versionAfter = versionAfter;
        this.previousState = previousState;
        this.newState = newState;
        this.performedByAdminId = performedByAdminId;
        this.reason = reason;
        this.timestamp = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
    }

    public String getConstraintId() {
        return constraintId;
    }

    public void setConstraintId(String constraintId) {
        this.constraintId = constraintId;
    }

    public ConstraintAuditAction getAction() {
        return action;
    }

    public void setAction(ConstraintAuditAction action) {
        this.action = action;
    }

    public int getVersionBefore() {
        return versionBefore;
    }

    public void setVersionBefore(int versionBefore) {
        this.versionBefore = versionBefore;
    }

    public int getVersionAfter() {
        return versionAfter;
    }

    public void setVersionAfter(int versionAfter) {
        this.versionAfter = versionAfter;
    }

    public Map<String, Object> getPreviousState() {
        return previousState;
    }

    public void setPreviousState(Map<String, Object> previousState) {
        this.previousState = previousState;
    }

    public Map<String, Object> getNewState() {
        return newState;
    }

    public void setNewState(Map<String, Object> newState) {
        this.newState = newState;
    }

    public String getPerformedByAdminId() {
        return performedByAdminId;
    }

    public void setPerformedByAdminId(String performedByAdminId) {
        this.performedByAdminId = performedByAdminId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
