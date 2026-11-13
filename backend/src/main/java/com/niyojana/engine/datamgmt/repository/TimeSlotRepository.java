package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.TimeSlot;
import com.niyojana.engine.datamgmt.enums.SlotType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotRepository extends MongoRepository<TimeSlot, String> {
    Optional<TimeSlot> findByInstitutionIdAndId(String institutionId, String id);
    List<TimeSlot> findByInstitutionId(String institutionId);
    List<TimeSlot> findByInstitutionIdAndDayOfWeek(String institutionId, DayOfWeek dayOfWeek);
    List<TimeSlot> findByInstitutionIdAndSlotType(String institutionId, SlotType slotType);
    List<TimeSlot> findByInstitutionIdAndBreakFalse(String institutionId);
    Optional<TimeSlot> findByInstitutionIdAndDayOfWeekAndPeriodIndex(String institutionId, DayOfWeek dayOfWeek, Integer periodIndex);
    Optional<TimeSlot> findByInstitutionIdAndDayOfWeekAndStartTime(String institutionId, DayOfWeek dayOfWeek, String startTime);
    boolean existsByInstitutionIdAndDayOfWeekAndStartTime(String institutionId, DayOfWeek dayOfWeek, String startTime);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
