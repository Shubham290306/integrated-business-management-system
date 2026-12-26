package com.ibms.backend.dto;

import com.ibms.backend.model.enums.JobStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record JobRequest(
        @NotBlank(message = "Job title is required")
        @Size(max = 150, message = "Job title must be at most 150 characters")
        String title,

        String description,

        @Size(max = 150, message = "Qualification must be at most 150 characters")
        String qualification,

        @Size(max = 50, message = "Required experience must be at most 50 characters")
        String requiredExperience,

        @DecimalMin(value = "0.0", message = "Minimum salary cannot be negative")
        BigDecimal salaryMin,

        @DecimalMin(value = "0.0", message = "Maximum salary cannot be negative")
        BigDecimal salaryMax,

        @Size(max = 100, message = "Location must be at most 100 characters")
        String location,

        JobStatus status
) {
}
