package com.niyojana.engine.execution;

import com.niyojana.engine.datamgmt.document.ConstraintEntity;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshotItem;
import com.niyojana.engine.datamgmt.enums.ConstraintStatus;
import com.niyojana.engine.datamgmt.repository.ConstraintEntityRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Engine 3: Point-in-Time Constraint Snapshot Generator (OS)
 * 
 * Freezes the active, confirmed institutional constraint rules into an immutable
 * snapshot, decoupling the in-flight solver from concurrent administrative mutations.
 */
@Component
public class PointInTimeConstraintSnapshotGenerator {

    private final ConstraintEntityRepository constraintRepository;

    public PointInTimeConstraintSnapshotGenerator(ConstraintEntityRepository constraintRepository) {
        this.constraintRepository = constraintRepository;
    }

    public ConstraintSnapshot generateSnapshot(String institutionId) {
        List<ConstraintEntity> confirmedConstraints = constraintRepository
                .findByInstitutionIdAndStatusAndActiveTrue(institutionId, ConstraintStatus.CONFIRMED);

        List<ConstraintSnapshotItem> items = confirmedConstraints.stream()
                .map(c -> new ConstraintSnapshotItem(
                        c.getId(),
                        c.getVersion(),
                        c.getType(),
                        c.isMandatory(),
                        c.getTargetEntity(),
                        c.getTargetId(),
                        c.getParameters()
                ))
                .toList();

        return new ConstraintSnapshot(Instant.now(), items);
    }
}
