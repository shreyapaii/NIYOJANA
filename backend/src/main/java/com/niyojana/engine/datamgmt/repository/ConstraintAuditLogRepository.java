package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.ConstraintAuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConstraintAuditLogRepository extends MongoRepository<ConstraintAuditLog, String> {
    Optional<ConstraintAuditLog> findByInstitutionIdAndId(String institutionId, String id);
    List<ConstraintAuditLog> findByInstitutionId(String institutionId);
    List<ConstraintAuditLog> findByInstitutionIdAndConstraintIdOrderByTimestampDesc(String institutionId, String constraintId);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
}
