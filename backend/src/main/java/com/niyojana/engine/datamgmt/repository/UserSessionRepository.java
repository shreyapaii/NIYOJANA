package com.niyojana.engine.datamgmt.repository;

import com.niyojana.engine.datamgmt.document.UserSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends MongoRepository<UserSession, String> {

    Optional<UserSession> findByCurrentRefreshTokenHash(String currentRefreshTokenHash);

    Optional<UserSession> findByPreviousRefreshTokenHash(String previousRefreshTokenHash);

    List<UserSession> findByUserIdAndRevokedFalse(String userId);

    List<UserSession> findByUserId(String userId);
}
