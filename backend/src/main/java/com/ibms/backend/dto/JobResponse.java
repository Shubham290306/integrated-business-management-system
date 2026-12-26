package com.ibms.backend.dto;

import com.ibms.backend.model.Job;
import com.ibms.backend.model.enums.JobStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JobResponse(
        Long id,
        String title,
        String description,
        String qualification,
        String requiredExperience,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String location,
        JobStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getQualification(),
                job.getRequiredExperience(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getLocation(),
                job.getStatus(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
