package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.BusDriver;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusDriverRepository extends MongoRepository<BusDriver, String> {
    Optional<BusDriver> findByInstitutionIdAndId(String institutionId, String id);
    List<BusDriver> findByInstitutionId(String institutionId);
    List<BusDriver> findByInstitutionIdAndActiveTrue(String institutionId);
    Optional<BusDriver> findByInstitutionIdAndEmployeeCode(String institutionId, String employeeCode);
    Optional<BusDriver> findByInstitutionIdAndLicenseNumber(String institutionId, String licenseNumber);
    boolean existsByInstitutionIdAndEmployeeCode(String institutionId, String employeeCode);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
