package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.Teacher;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends MongoRepository<Teacher, String> {
    List<Teacher> findByInstitutionId(String institutionId);
    List<Teacher> findByInstitutionIdAndActiveTrue(String institutionId);
    List<Teacher> findByInstitutionIdAndDepartment(String institutionId, String department);
    Optional<Teacher> findByInstitutionIdAndEmployeeCode(String institutionId, String employeeCode);
    boolean existsByInstitutionIdAndEmployeeCode(String institutionId, String employeeCode);
}
