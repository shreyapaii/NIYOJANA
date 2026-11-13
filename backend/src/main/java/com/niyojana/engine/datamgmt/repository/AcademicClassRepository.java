package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.AcademicClass;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicClassRepository extends MongoRepository<AcademicClass, String> {
    Optional<AcademicClass> findByInstitutionIdAndId(String institutionId, String id);
    List<AcademicClass> findByInstitutionId(String institutionId);
    List<AcademicClass> findByInstitutionIdAndAcademicYear(String institutionId, String academicYear);
    List<AcademicClass> findByInstitutionIdAndDepartmentAndSemester(String institutionId, String department, int semester);
    Optional<AcademicClass> findByInstitutionIdAndNameAndAcademicYear(String institutionId, String name, String academicYear);
    boolean existsByInstitutionIdAndNameAndAcademicYear(String institutionId, String name, String academicYear);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
