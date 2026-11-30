package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.SubjectType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateSubjectRequest {

    @NotBlank(message = "code is mandatory (e.g., CS501)")
    private String code;

    @NotBlank(message = "name is mandatory")
    private String name;

    @Min(value = 1, message = "credits must be at least 1")
    private int credits;

    @NotNull(message = "type is mandatory")
    private SubjectType type = SubjectType.THEORY;

    @Min(value = 1, message = "weeklyPeriods must be at least 1")
    private int weeklyPeriods;

    private boolean requiresConsecutive = false;

    public CreateSubjectRequest() {
    }

    public CreateSubjectRequest(String code, String name, int credits, SubjectType type, int weeklyPeriods, boolean requiresConsecutive) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.type = type;
        this.weeklyPeriods = weeklyPeriods;
        this.requiresConsecutive = requiresConsecutive;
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

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public SubjectType getType() {
        return type;
    }

    public void setType(SubjectType type) {
        this.type = type;
    }

    public int getWeeklyPeriods() {
        return weeklyPeriods;
    }

    public void setWeeklyPeriods(int weeklyPeriods) {
        this.weeklyPeriods = weeklyPeriods;
    }

    public boolean isRequiresConsecutive() {
        return requiresConsecutive;
    }

    public void setRequiresConsecutive(boolean requiresConsecutive) {
        this.requiresConsecutive = requiresConsecutive;
    }
}
