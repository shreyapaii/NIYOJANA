package com.niyojana.engine.datamgmt.embedded;

import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;

import java.util.Collections;
import java.util.Map;

/**
 * Immutable representation of a confirmed constraint active at the moment a scheduling job was dispatched
 */
public class ConstraintSnapshotItem {

    private String constraintId;
    private int version;
    private ConstraintType type;
    private boolean mandatory;
    private TargetEntityType targetEntity;
    private String targetId;
    private Map<String, Object> parameters;

    public ConstraintSnapshotItem() {
    }

    public ConstraintSnapshotItem(String constraintId, int version, ConstraintType type, boolean mandatory,
                                  TargetEntityType targetEntity, String targetId, Map<String, Object> parameters) {
        this.constraintId = constraintId;
        this.version = version;
        this.type = type;
        this.mandatory = mandatory;
        this.targetEntity = targetEntity;
        this.targetId = targetId;
        this.parameters = parameters != null ? Collections.unmodifiableMap(parameters) : Collections.emptyMap();
    }

    public String getConstraintId() {
        return constraintId;
    }

    public void setConstraintId(String constraintId) {
        this.constraintId = constraintId;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public ConstraintType getType() {
        return type;
    }

    public void setType(ConstraintType type) {
        this.type = type;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public TargetEntityType getTargetEntity() {
        return targetEntity;
    }

    public void setTargetEntity(TargetEntityType targetEntity) {
        this.targetEntity = targetEntity;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
}
