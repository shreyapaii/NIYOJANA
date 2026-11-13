package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.ConstraintStatus;
import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Constraint Rule Definition
 * Supports NLP-suggested proposals and confirmed institutional rules.
 * Every administrative update increments the version field.
 */
@Document(collection = "constraints")
@CompoundIndexes({
        @CompoundIndex(name = "inst_target_idx", def = "{'institutionId': 1, 'targetEntity': 1, 'targetId': 1}"),
        @CompoundIndex(name = "inst_status_active_idx", def = "{'institutionId': 1, 'status': 1, 'active': 1}")
})
public class ConstraintEntity {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotNull(message = "type is mandatory")
    private ConstraintType type;

    private boolean mandatory = true;

    @NotNull(message = "targetEntity is mandatory")
    private TargetEntityType targetEntity;

    @NotBlank(message = "targetId is mandatory")
    private String targetId;

    private Map<String, Object> parameters = new HashMap<>();

    private String naturalLanguageSource;

    @NotNull(message = "status is mandatory")
    private ConstraintStatus status = ConstraintStatus.PROPOSED;

    @Min(value = 1, message = "version must be >= 1")
    private int version = 1;

    private boolean active = true;

    private String reviewedBy;

    private Instant reviewedAt;

    @CreatedDate
    private Instant createdAt = Instant.now();

    @LastModifiedDate
    private Instant updatedAt = Instant.now();

    public ConstraintEntity() {
    }

    public ConstraintEntity(String institutionId, ConstraintType type, boolean mandatory,
                            TargetEntityType targetEntity, String targetId, Map<String, Object> parameters) {
        this.institutionId = institutionId;
        this.type = type;
        this.mandatory = mandatory;
        this.targetEntity = targetEntity;
        this.targetId = targetId;
        this.parameters = parameters != null ? parameters : new HashMap<>();
        this.status = ConstraintStatus.PROPOSED;
        this.version = 1;
        this.active = true;
    }

    /**
     * Mutates the constraint parameters and increments the version deterministically
     */
    public void updateParameters(Map<String, Object> newParams, String adminUserId) {
        this.parameters = newParams != null ? newParams : new HashMap<>();
        this.version++;
        this.reviewedBy = adminUserId;
        this.reviewedAt = Instant.now();
        this.updatedAt = Instant.now();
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

    public ConstraintStatus getStatus() {
        return status;
    }

    public void setStatus(ConstraintStatus status) {
        this.status = status;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
