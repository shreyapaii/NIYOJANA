package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.ConstraintStatus;

import java.util.Map;

public class UpdateConstraintRequest {

    private Map<String, Object> parameters;

    private Boolean mandatory;

    private ConstraintStatus status;

    private Boolean active;

    private String reason;

    public UpdateConstraintRequest() {
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public Boolean getMandatory() {
        return mandatory;
    }

    public void setMandatory(Boolean mandatory) {
        this.mandatory = mandatory;
    }

    public ConstraintStatus getStatus() {
        return status;
    }

    public void setStatus(ConstraintStatus status) {
        this.status = status;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
