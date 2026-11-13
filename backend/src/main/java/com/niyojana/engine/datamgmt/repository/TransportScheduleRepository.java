package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.datamgmt.enums.TripType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportScheduleRepository extends MongoRepository<TransportSchedule, String> {
    List<TransportSchedule> findByInstitutionId(String institutionId);
    List<TransportSchedule> findByInstitutionIdAndActiveTrue(String institutionId);
    List<TransportSchedule> findByInstitutionIdAndRouteId(String institutionId, String routeId);
    List<TransportSchedule> findByInstitutionIdAndTripType(String institutionId, TripType tripType);
    List<TransportSchedule> findByInstitutionIdAndVehicleId(String institutionId, String vehicleId);
    List<TransportSchedule> findByInstitutionIdAndDriverId(String institutionId, String driverId);
}
