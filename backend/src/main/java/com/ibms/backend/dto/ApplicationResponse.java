package com.ibms.backend.dto;

import com.ibms.backend.model.JobApplication;
import com.ibms.backend.model.enums.ApplicationStatus;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String jobLocation,
        Long candidateId,
        String candidateName,
        String candidateEmail,
        ApplicationStatus status,
        LocalDateTime appliedAt
) {
    public static ApplicationResponse from(JobApplication app) {
        return new ApplicationResponse(
                app.getId(),
                app.getJob().getId(),
                app.getJob().getTitle(),
                app.getJob().getLocation(),
                app.getCandidate().getId(),
                app.getCandidate().getFullName(),
                app.getCandidate().getEmail(),
                app.getStatus(),
                app.getAppliedAt()
        );
    }
}
