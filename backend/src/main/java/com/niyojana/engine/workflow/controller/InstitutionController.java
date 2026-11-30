package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.workflow.dto.CreateInstitutionRequest;
import com.niyojana.engine.workflow.dto.UpdateInstitutionRequest;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.service.InstitutionService;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/institutions")
public class InstitutionController {

    private final InstitutionService institutionService;

    @Autowired
    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @GetMapping
    public ResponseEntity<List<Institution>> getInstitutions() {
        TenantContext ctx = TenantContextHolder.getContext();
        if (ctx != null && ctx.isGlobal()) {
            return ResponseEntity.ok(institutionService.getAllInstitutions());
        } else if (ctx != null) {
            String instId = ctx.getActiveTenantId();
            return ResponseEntity.ok(List.of(institutionService.getInstitutionById(instId)));
        }
        return ResponseEntity.ok(institutionService.getActiveInstitutions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Institution> getInstitutionById(@PathVariable String id) {
        return ResponseEntity.ok(institutionService.getInstitutionById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Institution> createInstitution(@Valid @RequestBody CreateInstitutionRequest request) {
        return ResponseEntity.ok(institutionService.createInstitution(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Institution> updateInstitution(
            @PathVariable String id,
            @Valid @RequestBody UpdateInstitutionRequest request) {
        return ResponseEntity.ok(institutionService.updateInstitution(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse> deleteInstitution(@PathVariable String id) {
        institutionService.deleteInstitution(id);
        return ResponseEntity.ok(ApiResponse.success("Institution deleted: " + id));
    }
}
