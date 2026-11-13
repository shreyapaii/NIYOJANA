package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.BusVehicle;
import com.niyojana.engine.datamgmt.enums.VehicleStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusVehicleRepository extends MongoRepository<BusVehicle, String> {
    Optional<BusVehicle> findByInstitutionIdAndId(String institutionId, String id);
    List<BusVehicle> findByInstitutionId(String institutionId);
    List<BusVehicle> findByInstitutionIdAndStatus(String institutionId, VehicleStatus status);
    Optional<BusVehicle> findByInstitutionIdAndRegistrationNumber(String institutionId, String registrationNumber);
    Optional<BusVehicle> findByInstitutionIdAndBusNumber(String institutionId, String busNumber);
    boolean existsByInstitutionIdAndRegistrationNumber(String institutionId, String registrationNumber);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
