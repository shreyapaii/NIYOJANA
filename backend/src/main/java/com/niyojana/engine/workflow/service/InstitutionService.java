package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.embedded.OperatingHours;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.engine.workflow.dto.CreateInstitutionRequest;
import com.niyojana.engine.workflow.dto.UpdateInstitutionRequest;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class InstitutionService {

    private final InstitutionRepository institutionRepository;

    @Autowired
    public InstitutionService(InstitutionRepository institutionRepository) {
        this.institutionRepository = Objects.requireNonNull(institutionRepository, "institutionRepository must not be null");
    }

    public List<Institution> getAllInstitutions() {
        return institutionRepository.findAll();
    }

    public List<Institution> getActiveInstitutions() {
        return institutionRepository.findAll().stream()
                .filter(Institution::isActive)
                .toList();
    }

    public Institution getInstitutionById(String id) {
        Institution inst = institutionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Institution not found: " + id));

        // Enforce tenant boundary: institutional users can only read their own institution
        TenantContext ctx = TenantContextHolder.getContext();
        if (ctx != null && !ctx.isGlobal()) {
            if (!id.equalsIgnoreCase(ctx.institutionId()) && !id.equalsIgnoreCase(ctx.getActiveTenantId())) {
                throw new TenantAccessDeniedException("Unauthorized access to institution " + id);
            }
        }
        return inst;
    }

    public Institution createInstitution(CreateInstitutionRequest req) {
        if (Institution.GLOBAL_TENANT_ID.equalsIgnoreCase(req.getCode())) {
            throw new IllegalArgumentException("'GLOBAL' is a reserved system identifier and cannot be used as an institution code");
        }
        if (institutionRepository.existsByCodeIgnoreCase(req.getCode())) {
            throw new IllegalArgumentException("Institution code '" + req.getCode() + "' is already registered");
        }

        Institution institution = new Institution(req.getName(), req.getCode(), req.getContactEmail());
        if (req.getOpeningTime() != null && req.getClosingTime() != null) {
            institution.setOperatingHours(new OperatingHours(req.getOpeningTime(), req.getClosingTime()));
        }
        return institutionRepository.save(institution);
    }

    public Institution updateInstitution(String id, UpdateInstitutionRequest req) {
        Institution inst = institutionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Institution not found: " + id));

        inst.setName(req.getName());
        if (req.getContactEmail() != null) {
            inst.setContactEmail(req.getContactEmail());
        }
        if (req.getOpeningTime() != null && req.getClosingTime() != null) {
            inst.setOperatingHours(new OperatingHours(req.getOpeningTime(), req.getClosingTime()));
        }
        if (req.getActive() != null) {
            inst.setActive(req.getActive());
        }
        inst.setUpdatedAt(Instant.now());
        return institutionRepository.save(inst);
    }

    public void deleteInstitution(String id) {
        if (!institutionRepository.existsById(id)) {
            throw new IllegalArgumentException("Institution not found: " + id);
        }
        institutionRepository.deleteById(id);
    }

    public Institution setInstitutionStatus(String id, boolean active) {
        Institution inst = institutionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Institution not found: " + id));
        inst.setActive(active);
        inst.setUpdatedAt(Instant.now());
        return institutionRepository.save(inst);
    }
}
