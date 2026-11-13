package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.BusRoute;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRouteRepository extends MongoRepository<BusRoute, String> {
    Optional<BusRoute> findByInstitutionIdAndId(String institutionId, String id);
    List<BusRoute> findByInstitutionId(String institutionId);
    List<BusRoute> findByInstitutionIdAndActiveTrue(String institutionId);
    Optional<BusRoute> findByInstitutionIdAndRouteName(String institutionId, String routeName);
    boolean existsByInstitutionIdAndRouteName(String institutionId, String routeName);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
