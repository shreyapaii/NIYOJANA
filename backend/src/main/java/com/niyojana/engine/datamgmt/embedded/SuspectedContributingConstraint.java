package com.niyojana.engine.datamgmt.embedded;

import com.niyojana.engine.datamgmt.enums.ConstraintType;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;

/**
 * Category 3: Suspected contributing constraints that pruned candidate slots from an unassigned variable's domain.
 * Correlational evidence only; never reported as the definitive sole root cause.
 */
public class SuspectedContributingConstraint {

    private String constraintId;
    private int version;
    private ConstraintType ruleType;
    private TargetEntityType targetEntity;
    private String targetName;
    private int candidateSlotsPruned;
    private String pruningEvidence;
    private boolean soleCause;

    public SuspectedContributingConstraint() {
        this.soleCause = false;
    }

    public SuspectedContributingConstraint(String constraintId, int version, ConstraintType ruleType,
                                           TargetEntityType targetEntity, String targetName,
                                           int candidateSlotsPruned, String pruningEvidence) {
        this.constraintId = constraintId;
        this.version = version;
        this.ruleType = ruleType;
        this.targetEntity = targetEntity;
        this.targetName = targetName;
        this.candidateSlotsPruned = candidateSlotsPruned;
        this.pruningEvidence = pruningEvidence;
        this.soleCause = false;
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

    public ConstraintType getRuleType() {
        return ruleType;
    }

    public void setRuleType(ConstraintType ruleType) {
        this.ruleType = ruleType;
    }

    public TargetEntityType getTargetEntity() {
        return targetEntity;
    }

    public void setTargetEntity(TargetEntityType targetEntity) {
        this.targetEntity = targetEntity;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public int getCandidateSlotsPruned() {
        return candidateSlotsPruned;
    }

    public void setCandidateSlotsPruned(int candidateSlotsPruned) {
        this.candidateSlotsPruned = candidateSlotsPruned;
    }

    public String getPruningEvidence() {
        return pruningEvidence;
    }

    public void setPruningEvidence(String pruningEvidence) {
        this.pruningEvidence = pruningEvidence;
    }

    public boolean isSoleCause() {
        return soleCause;
    }

    public void setSoleCause(boolean soleCause) {
        this.soleCause = soleCause;
    }
}
