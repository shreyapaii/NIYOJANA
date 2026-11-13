package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.SchedulingJob;
import com.niyojana.engine.datamgmt.enums.JobState;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchedulingJobRepository extends MongoRepository<SchedulingJob, String> {
    Optional<SchedulingJob> findByInstitutionIdAndId(String institutionId, String id);
    List<SchedulingJob> findByInstitutionId(String institutionId);
    List<SchedulingJob> findByInstitutionIdAndStatus(String institutionId, JobState status);
    List<SchedulingJob> findByInstitutionIdOrderByQueuedAtDesc(String institutionId);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
}
