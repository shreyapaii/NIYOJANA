package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.Institution;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstitutionRepository extends MongoRepository<Institution, String> {
    Optional<Institution> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
}
