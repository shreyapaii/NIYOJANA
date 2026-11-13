package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.PersonalEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Personal Workspace Repository
 * Strictly queries by userId. Zero institutional keys.
 */
@Repository
public interface PersonalEventRepository extends MongoRepository<PersonalEvent, String> {
    Optional<PersonalEvent> findByUserIdAndId(String userId, String id);
    List<PersonalEvent> findByUserId(String userId);
    List<PersonalEvent> findByUserIdAndEventDate(String userId, LocalDate eventDate);
    List<PersonalEvent> findByUserIdAndEventDateBetween(String userId, LocalDate startDate, LocalDate endDate);
    long countByUserIdAndEventDate(String userId, LocalDate eventDate);
    boolean existsByUserIdAndId(String userId, String id);
    void deleteByUserIdAndId(String userId, String id);
}
