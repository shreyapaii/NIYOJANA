package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.ConstraintEntity;
import com.niyojana.engine.datamgmt.enums.ConstraintStatus;
import com.niyojana.engine.datamgmt.enums.TargetEntityType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConstraintEntityRepository extends MongoRepository<ConstraintEntity, String> {
    Optional<ConstraintEntity> findByInstitutionIdAndId(String institutionId, String id);
    List<ConstraintEntity> findByInstitutionId(String institutionId);
    List<ConstraintEntity> findByInstitutionIdAndStatus(String institutionId, ConstraintStatus status);
    List<ConstraintEntity> findByInstitutionIdAndStatusAndActiveTrue(String institutionId, ConstraintStatus status);
    List<ConstraintEntity> findByInstitutionIdAndTargetEntityAndTargetId(String institutionId, TargetEntityType targetEntity, String targetId);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
