package com.ibms.backend.controller;

import com.ibms.backend.dto.ApplicationRequest;
import com.ibms.backend.dto.ApplicationResponse;
import com.ibms.backend.dto.ApplicationStatusRequest;
import com.ibms.backend.service.JobApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping
    public List<ApplicationResponse> listApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) Long candidateId) {
        return jobApplicationService.getApplications(jobId, candidateId);
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobApplicationService.createApplication(request));
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest request) {
        return jobApplicationService.updateApplicationStatus(id, request.status());
    }
}
