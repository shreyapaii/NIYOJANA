package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.Subject;
import com.niyojana.engine.datamgmt.enums.SubjectType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends MongoRepository<Subject, String> {
    Optional<Subject> findByInstitutionIdAndId(String institutionId, String id);
    List<Subject> findByInstitutionId(String institutionId);
    List<Subject> findByInstitutionIdAndActiveTrue(String institutionId);
    List<Subject> findByInstitutionIdAndType(String institutionId, SubjectType type);
    Optional<Subject> findByInstitutionIdAndCodeIgnoreCase(String institutionId, String code);
    boolean existsByInstitutionIdAndCodeIgnoreCase(String institutionId, String code);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
