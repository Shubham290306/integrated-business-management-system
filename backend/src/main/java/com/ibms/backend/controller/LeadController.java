package com.ibms.backend.controller;

import com.ibms.backend.dto.LeadAssignRequest;
import com.ibms.backend.dto.LeadRequest;
import com.ibms.backend.dto.LeadResponse;
import com.ibms.backend.dto.LeadStatusRequest;
import com.ibms.backend.model.enums.LeadStatus;
import com.ibms.backend.service.LeadService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @GetMapping
    public List<LeadResponse> listLeads(
            @RequestParam(required = false) LeadStatus status,
            @RequestParam(required = false) String keyword) {
        return leadService.listLeads(status, keyword);
    }

    @GetMapping("/{id}")
    public LeadResponse getLead(@PathVariable Long id) {
        return leadService.getLead(id);
    }

    @PostMapping
    public ResponseEntity<LeadResponse> createLead(@Valid @RequestBody LeadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leadService.createLead(request));
    }

    @PutMapping("/{id}")
    public LeadResponse updateLead(
            @PathVariable Long id,
            @Valid @RequestBody LeadRequest request) {
        return leadService.updateLead(id, request);
    }

    @PatchMapping("/{id}/status")
    public LeadResponse updateLeadStatus(
            @PathVariable Long id,
            @Valid @RequestBody LeadStatusRequest request) {
        return leadService.updateStatus(id, request.status());
    }

    @PatchMapping("/{id}/assign")
    public LeadResponse assignExecutive(
            @PathVariable Long id,
            @Valid @RequestBody LeadAssignRequest request) {
        return leadService.assignExecutive(id, request.assignedUserId());
    }

    @PostMapping("/{id}/convert")
    public LeadResponse convertToClient(@PathVariable Long id) {
        return leadService.convertToClient(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLead(@PathVariable Long id) {
        leadService.deleteLead(id);
        return ResponseEntity.noContent().build();
    }
}
