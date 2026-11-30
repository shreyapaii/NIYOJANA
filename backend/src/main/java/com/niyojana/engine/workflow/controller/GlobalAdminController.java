package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.datamgmt.repository.UserRepository;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.service.InstitutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/global")
@PreAuthorize("hasRole('SUPER_ADMIN') and T(com.niyojana.security.tenant.TenantContextHolder).isGlobal()")
public class GlobalAdminController {

    private final InstitutionService institutionService;
    private final InstitutionRepository institutionRepository;
    private final UserRepository userRepository;

    @Autowired
    public GlobalAdminController(
            InstitutionService institutionService,
            InstitutionRepository institutionRepository,
            UserRepository userRepository) {
        this.institutionService = institutionService;
        this.institutionRepository = institutionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getPlatformHealth() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("platformMode", "GLOBAL");
        health.put("totalInstitutions", institutionRepository.count());
        health.put("totalUsers", userRepository.count());
        health.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(health);
    }

    @GetMapping("/institutions")
    public ResponseEntity<List<Institution>> getGlobalInstitutions() {
        return ResponseEntity.ok(institutionService.getAllInstitutions());
    }

    @PatchMapping("/institutions/{id}/status")
    public ResponseEntity<Institution> setInstitutionStatus(
            @PathVariable String id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(institutionService.setInstitutionStatus(id, active));
    }
}
