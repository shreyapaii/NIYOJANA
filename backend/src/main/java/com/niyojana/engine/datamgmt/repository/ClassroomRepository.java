package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.Classroom;
import com.niyojana.engine.datamgmt.enums.RoomType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassroomRepository extends MongoRepository<Classroom, String> {
    Optional<Classroom> findByInstitutionIdAndId(String institutionId, String id);
    List<Classroom> findByInstitutionId(String institutionId);
    List<Classroom> findByInstitutionIdAndActiveTrue(String institutionId);
    List<Classroom> findByInstitutionIdAndRoomType(String institutionId, RoomType roomType);
    Optional<Classroom> findByInstitutionIdAndRoomNumberAndBuilding(String institutionId, String roomNumber, String building);
    boolean existsByInstitutionIdAndRoomNumberAndBuilding(String institutionId, String roomNumber, String building);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
    void deleteByInstitutionIdAndId(String institutionId, String id);
}
