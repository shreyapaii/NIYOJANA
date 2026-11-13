package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.SubjectType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "subjects")
@CompoundIndexes({
        @CompoundIndex(name = "inst_subject_code_unique_idx", def = "{'institutionId': 1, 'code': 1}", unique = true),
        @CompoundIndex(name = "inst_subject_type_idx", def = "{'institutionId': 1, 'type': 1}")
})
public class Subject {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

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

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public Subject() {
    }

    public Subject(String institutionId, String code, String name, int credits, SubjectType type, int weeklyPeriods) {
        this.institutionId = institutionId;
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.type = type;
        this.weeklyPeriods = weeklyPeriods;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
