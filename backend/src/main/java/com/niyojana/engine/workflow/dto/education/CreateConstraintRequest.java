package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.HashMap;
import java.util.Map;

public class CreateConstraintRequest {

    @NotNull(message = "type is mandatory")
    private ConstraintType type;

    private boolean mandatory = true;

    @NotNull(message = "targetEntity is mandatory")
    private TargetEntityType targetEntity;

    @NotBlank(message = "targetId is mandatory")
    private String targetId;

    private Map<String, Object> parameters = new HashMap<>();

    private String naturalLanguageSource;

    public CreateConstraintRequest() {
    }

    public CreateConstraintRequest(ConstraintType type, boolean mandatory, TargetEntityType targetEntity,
                                   String targetId, Map<String, Object> parameters, String naturalLanguageSource) {
        this.type = type;
        this.mandatory = mandatory;
        this.targetEntity = targetEntity;
        this.targetId = targetId;
        this.parameters = parameters != null ? parameters : new HashMap<>();
        this.naturalLanguageSource = naturalLanguageSource;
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
        this.parameters = parameters != null ? parameters : new HashMap<>();
    }

    public String getNaturalLanguageSource() {
        return naturalLanguageSource;
    }

    public void setNaturalLanguageSource(String naturalLanguageSource) {
        this.naturalLanguageSource = naturalLanguageSource;
    }
}
