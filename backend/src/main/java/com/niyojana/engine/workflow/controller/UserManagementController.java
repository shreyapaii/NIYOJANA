package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.workflow.dto.CreateUserRequest;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/institutions/{institutionId}/users")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN')")
public class UserManagementController {

    private final UserManagementService userManagementService;

    @Autowired
    public UserManagementController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping
    public ResponseEntity<List<User>> getUsersByInstitution(@PathVariable String institutionId) {
        return ResponseEntity.ok(userManagementService.getUsersByInstitution(institutionId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(
            @PathVariable String institutionId,
            @PathVariable String userId) {
        return ResponseEntity.ok(userManagementService.getUserById(institutionId, userId));
    }

    @PostMapping
    public ResponseEntity<User> createUser(
            @PathVariable String institutionId,
            @Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userManagementService.createUser(institutionId, request));
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<User> setUserStatus(
            @PathVariable String institutionId,
            @PathVariable String userId,
            @RequestParam boolean active) {
        return ResponseEntity.ok(userManagementService.setUserStatus(institutionId, userId, active));
    }
}
