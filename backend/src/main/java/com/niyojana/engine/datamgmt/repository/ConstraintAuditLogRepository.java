package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.ConstraintAuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConstraintAuditLogRepository extends MongoRepository<ConstraintAuditLog, String> {
    List<ConstraintAuditLog> findByInstitutionId(String institutionId);
    List<ConstraintAuditLog> findByInstitutionIdAndConstraintIdOrderByTimestampDesc(String institutionId, String constraintId);
}
