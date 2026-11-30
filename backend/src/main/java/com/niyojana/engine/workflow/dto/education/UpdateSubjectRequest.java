package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.SubjectType;
import jakarta.validation.constraints.Min;

public class UpdateSubjectRequest {

    private String code;

    private String name;

    @Min(value = 1, message = "credits must be at least 1")
    private Integer credits;

    private SubjectType type;

    @Min(value = 1, message = "weeklyPeriods must be at least 1")
    private Integer weeklyPeriods;

    private Boolean requiresConsecutive;

    private Boolean active;

    public UpdateSubjectRequest() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public SubjectType getType() {
        return type;
    }

    public void setType(SubjectType type) {
        this.type = type;
    }

    public Integer getWeeklyPeriods() {
        return weeklyPeriods;
    }

    public void setWeeklyPeriods(Integer weeklyPeriods) {
        this.weeklyPeriods = weeklyPeriods;
    }

    public Boolean getRequiresConsecutive() {
        return requiresConsecutive;
    }

    public void setRequiresConsecutive(Boolean requiresConsecutive) {
        this.requiresConsecutive = requiresConsecutive;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
