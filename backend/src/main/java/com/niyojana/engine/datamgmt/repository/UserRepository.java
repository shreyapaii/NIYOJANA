package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByInstitutionIdAndId(String institutionId, String id);
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByInstitutionIdAndUsernameIgnoreCase(String institutionId, String username);
    List<User> findByInstitutionId(String institutionId);
    List<User> findByInstitutionIdAndRole(String institutionId, UserRole role);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByInstitutionIdAndUsernameIgnoreCase(String institutionId, String username);
    boolean existsByInstitutionIdAndId(String institutionId, String id);
}
