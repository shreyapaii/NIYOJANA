package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.Timetable;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimetableRepository extends MongoRepository<Timetable, String> {
    List<Timetable> findByInstitutionId(String institutionId);
    List<Timetable> findByInstitutionIdAndStatus(String institutionId, TimetableStatus status);
    List<Timetable> findByInstitutionIdAndAcademicYearAndDepartmentAndSemester(String institutionId, String academicYear, String department, int semester);
    Optional<Timetable> findBySchedulingJobId(String schedulingJobId);
}
