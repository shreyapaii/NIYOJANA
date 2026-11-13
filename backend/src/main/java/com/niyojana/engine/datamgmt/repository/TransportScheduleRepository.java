package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.datamgmt.enums.TripType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransportScheduleRepository extends MongoRepository<TransportSchedule, String> {
    Optional<TransportSchedule> findByInstitutionIdAndId(String institutionId, String id);
    List<TransportSchedule> findByInstitutionId(String institutionId);
    List<TransportSchedule> findByInstitutionIdAndActiveTrue(String institutionId);
    List<TransportSchedule> findByInstitutionIdAndRouteId(String institutionId, String routeId);
    List<TransportSchedule> findByInstitutionIdAndTripType(String institutionId, TripType tripType);
    List<TransportSchedule> findByInstitutionIdAndVehicleId(String institutionId, String vehicleId);
    List<TransportSchedule> findByInstitutionIdAndDriverId(String institutionId, String driverId);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
