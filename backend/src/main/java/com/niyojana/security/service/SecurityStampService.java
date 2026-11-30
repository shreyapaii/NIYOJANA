package com.niyojana.security.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Engine 2 (Web Interaction & Security) + Engine 4 (Scheduling Data Management)
 * 
 * High-performance, version-fenced Security Stamp Validation Service.
 * 
 * Invariants:
 * 1. Bounded In-Memory Cache: Uses Caffeine cache with bounded TTL (default 30 seconds)
 *    and maximum size to avoid per-request datastore roundtrips while ensuring fast revocation.
 * 2. Version-Fenced Invalidation: Eliminates race conditions where a concurrent or lagging
 *    read could repopulate the cache with stale security state following an administrative update.
 *    Any read returning a version strictly lower than the fenced version is rejected and not cached.
 * 3. Fail-Closed Resilience: If MongoDB or the underlying datastore fails during stamp verification,
 *    the service fails closed by throwing an AuthenticationServiceException, guaranteeing that
 *    unverified tokens are never accepted.
 * 4. Active Status Enforcement: Suspended or inactive users fail stamp validation immediately.
 * 
 * Architectural Limitation Note (Distributed Invalidation):
 * The in-memory Caffeine cache and version fence provide node-local protection against stale MongoDB reads.
 * In a multi-instance (horizontally scaled) deployment, a state change or invalidation on Node A does not
 * synchronously evict or fence the cache on Node B. In such multi-instance environments, Node B's window
 * of potential stale reads is bounded by the cache TTL (default 30 seconds) unless a distributed invalidation
 * bus (such as Redis Pub/Sub, MongoDB Change Streams, or Kafka) is introduced in a subsequent phase.
 */
@Service
public class SecurityStampService {

    private static final Logger log = LoggerFactory.getLogger(SecurityStampService.class);

    private final UserRepository userRepository;
    private final Cache<String, UserSecurityState> stampCache;
    private final Cache<String, Long> minVersionFenceCache;

    public record UserSecurityState(
            String userId,
            String securityStamp,
            boolean active,
            Long version
    ) {}

    @Autowired
    public SecurityStampService(
            UserRepository userRepository,
            @Value("${security.stamp.cache.ttl-seconds:30}") long ttlSeconds,
            @Value("${security.stamp.cache.max-size:10000}") long maxSize) {
        this.userRepository = userRepository;

        this.stampCache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofSeconds(Math.max(5, ttlSeconds)))
                .maximumSize(Math.max(100, maxSize))
                .recordStats()
                .build();

        // Fence cache retains minimum acceptable versions across potential replica lag windows
        this.minVersionFenceCache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(2))
                .maximumSize(Math.max(100, maxSize))
                .build();
    }

    /**
     * Validates whether the presented security stamp matches the user's current security state.
     * 
     * @param userId The ID of the user to validate.
     * @param presentedStamp The stamp claim extracted from the JWT token.
     * @return true if the stamp is current and the user is active; false if revoked, inactive, or missing.
     * @throws AuthenticationServiceException on datastore failure (fail-closed guarantee).
     */
    public boolean validateSecurityStamp(String userId, String presentedStamp) {
        if (userId == null || userId.isBlank() || presentedStamp == null || presentedStamp.isBlank()) {
            return false;
        }

        UserSecurityState state = stampCache.getIfPresent(userId);

        if (state == null) {
            state = fetchAndCacheSecurityState(userId);
        }

        if (state == null) {
            log.debug("User {} not found during security stamp validation", userId);
            return false;
        }

        if (!state.active()) {
            log.warn("Security stamp validation rejected: user {} is inactive/suspended", userId);
            return false;
        }

        boolean stampMatches = presentedStamp.equals(state.securityStamp());
        if (!stampMatches) {
            log.warn("Security stamp mismatch for user {}: token stamp does not match active stamp", userId);
        }

        return stampMatches;
    }

    /**
     * Resolves security state from datastore on cache miss, enforcing version fencing and fail-closed behavior.
     */
    private UserSecurityState fetchAndCacheSecurityState(String userId) {
        User user;
        try {
            user = userRepository.findById(userId).orElse(null);
        } catch (DataAccessException e) {
            log.error("Fail-closed: MongoDB DataAccessException during security stamp fetch for user {}", userId, e);
            throw new AuthenticationServiceException("Security datastore failure during stamp verification (fail-closed)", e);
        } catch (Exception e) {
            log.error("Fail-closed: Unexpected datastore exception during security stamp fetch for user {}", userId, e);
            throw new AuthenticationServiceException("Security verification error (fail-closed)", e);
        }

        if (user == null) {
            return null;
        }

        Long minAcceptableVersion = minVersionFenceCache.getIfPresent(userId);
        Long fetchedVersion = user.getVersion();

        // Version-fence check: reject stale MongoDB reads after administrative update
        if (minAcceptableVersion != null && fetchedVersion != null && fetchedVersion < minAcceptableVersion) {
            log.warn("Stale read detected for user {}: fetched version {} < fenced min version {}",
                    userId, fetchedVersion, minAcceptableVersion);
            return null;
        }

        UserSecurityState newState = new UserSecurityState(
                user.getId(),
                user.getSecurityStamp(),
                user.isActive(),
                user.getVersion()
        );

        stampCache.put(userId, newState);
        return newState;
    }

    /**
     * Invalidates the security stamp cache for a user.
     */
    public void invalidate(String userId) {
        if (userId != null && !userId.isBlank()) {
            stampCache.invalidate(userId);
            log.debug("Invalidated security stamp cache for user {}", userId);
        }
    }

    /**
     * Version-aware invalidation: sets a fence version so stale reads cannot repopulate the cache.
     */
    public void invalidate(String userId, Long newVersion) {
        if (userId != null && !userId.isBlank()) {
            stampCache.invalidate(userId);
            if (newVersion != null) {
                minVersionFenceCache.asMap().compute(userId, (k, oldV) -> oldV == null ? newVersion : Math.max(oldV, newVersion));
            }
            log.debug("Version-aware invalidation for user {} with fence version {}", userId, newVersion);
        }
    }

    /**
     * Eagerly updates the cache with updated user security state.
     */
    public void cacheUser(User user) {
        if (user != null && user.getId() != null) {
            UserSecurityState state = new UserSecurityState(
                    user.getId(),
                    user.getSecurityStamp(),
                    user.isActive(),
                    user.getVersion()
            );
            stampCache.put(user.getId(), state);
            if (user.getVersion() != null) {
                minVersionFenceCache.put(user.getId(), user.getVersion());
            }
        }
    }

    /**
     * Rotates security stamp for a user in the datastore and eagerly updates the in-memory cache.
     * All previously issued JWT access tokens containing older stamps are immediately invalidated.
     * 
     * Invariants & Guarantees:
     * 1. Persistence Precedence: MongoDB save must succeed before the new stamp is cached or returned.
     * 2. Fail-Closed on Persistence Failure: If MongoDB save fails (network partition, timeout, write concern),
     *    the rotation fails safely by throwing AuthenticationServiceException without caching the unpersisted stamp.
     * 3. Version Increment & Fencing: Saving an entity with @Version increments the entity's version in MongoDB,
     *    which is then placed into minVersionFenceCache to prevent stale replica reads from reviving old state.
     * 4. Multi-Instance Invalidation Scope: Immediate cache eviction/update is node-local. In a multi-instance
     *    deployment, other instances will converge to the new stamp once their node-local Caffeine cache expires
     *    (bounded strictly by security.stamp.cache.ttl-seconds, default 30 seconds).
     * 
     * @param userId The ID of the user whose stamp is to be rotated.
     * @return The newly generated, persisted security stamp.
     */
    public String rotateSecurityStamp(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        User user;
        try {
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        } catch (DataAccessException e) {
            log.error("Fail-closed: MongoDB DataAccessException during security stamp rotation fetch for user {}", userId, e);
            throw new AuthenticationServiceException("Security datastore failure during stamp rotation (fail-closed)", e);
        }

        String newStamp = java.util.UUID.randomUUID().toString().replace("-", "");
        user.setSecurityStamp(newStamp);

        User updatedUser;
        try {
            updatedUser = userRepository.save(user);
        } catch (DataAccessException e) {
            log.error("Fail-closed: MongoDB DataAccessException during security stamp save for user {}", userId, e);
            stampCache.invalidate(userId);
            throw new AuthenticationServiceException("Security datastore failure during stamp persistence (fail-closed)", e);
        } catch (Exception e) {
            log.error("Fail-closed: Unexpected exception during security stamp save for user {}", userId, e);
            stampCache.invalidate(userId);
            throw new AuthenticationServiceException("Security datastore failure during stamp persistence (fail-closed)", e);
        }

        // Only after persistence succeeds, update node-local caches with incremented version
        cacheUser(updatedUser);
        log.info("Successfully rotated security stamp for user {} (new version {})", userId, updatedUser.getVersion());
        return newStamp;
    }

    public Long getFencedVersion(String userId) {
        if (userId == null) {
            return null;
        }
        return minVersionFenceCache.getIfPresent(userId);
    }

    public void clearAll() {
        stampCache.invalidateAll();
        minVersionFenceCache.invalidateAll();
    }

    public long getCacheSize() {
        return stampCache.estimatedSize();
    }

    public long getHitCount() {
        return stampCache.stats().hitCount();
    }

    public long getMissCount() {
        return stampCache.stats().missCount();
    }

    public long getEvictionCount() {
        return stampCache.stats().evictionCount();
    }

    public double getHitRate() {
        return stampCache.stats().hitRate();
    }
}
