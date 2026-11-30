package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.workflow.dto.CreateUserRequest;
import com.niyojana.security.service.SecurityStampService;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityStampService securityStampService;

    @Autowired
    public UserManagementService(
            UserRepository userRepository,
            InstitutionRepository institutionRepository,
            PasswordEncoder passwordEncoder,
            SecurityStampService securityStampService) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.institutionRepository = Objects.requireNonNull(institutionRepository, "institutionRepository must not be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder must not be null");
        this.securityStampService = Objects.requireNonNull(securityStampService, "securityStampService must not be null");
    }

    public List<User> getUsersByInstitution(String institutionId) {
        enforceInstitutionAccess(institutionId);
        return userRepository.findByInstitutionId(institutionId);
    }

    public User getUserById(String institutionId, String userId) {
        enforceInstitutionAccess(institutionId);
        return userRepository.findByInstitutionIdAndId(institutionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found in institution: " + userId));
    }

    public User createUser(String institutionId, CreateUserRequest request) {
        enforceInstitutionAccess(institutionId);

        // Institutional Admin role escalation prevention
        TenantContext ctx = TenantContextHolder.requireContext();
        if (ctx.role() == UserRole.INSTITUTION_ADMIN) {
            if (request.getRole() == UserRole.SUPER_ADMIN || request.getRole() == UserRole.INSTITUTION_ADMIN) {
                throw new TenantAccessDeniedException("Institutional administrators cannot create administrative accounts");
            }
        }

        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new IllegalArgumentException("Email '" + request.getEmail() + "' is already registered");
        }

        if (userRepository.existsByInstitutionIdAndUsernameIgnoreCase(institutionId, request.getUsername())) {
            throw new IllegalArgumentException("Username '" + request.getUsername() + "' is already taken in this institution");
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = new User(institutionId, request.getUsername(), request.getEmail(),
                passwordHash, request.getFullName(), request.getRole());
        user.setActive(true);
        user.setSecurityStamp(UUID.randomUUID().toString().replace("-", ""));

        return userRepository.save(user);
    }

    public User setUserStatus(String institutionId, String userId, boolean active) {
        enforceInstitutionAccess(institutionId);

        User user = userRepository.findByInstitutionIdAndId(institutionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setActive(active);
        User updated = userRepository.save(user);

        // If deactivated or status modified, rotate stamp to invalidate active tokens immediately
        securityStampService.rotateSecurityStamp(userId);

        return updated;
    }

    private void enforceInstitutionAccess(String institutionId) {
        TenantContext ctx = TenantContextHolder.requireContext();
        if (ctx.isGlobal()) {
            // Super admin in global mode must explicitly target the institution
            if (ctx.isTargeted() && !ctx.canAccessInstitution(institutionId)) {
                throw new TenantAccessDeniedException("Targeted institution mismatch");
            }
        } else {
            // Institutional user must match their home institution
            if (!institutionId.equalsIgnoreCase(ctx.institutionId())) {
                throw new TenantAccessDeniedException("Unauthorized cross-tenant access to institution: " + institutionId);
            }
        }
    }
}
