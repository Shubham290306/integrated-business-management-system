package com.ibms.backend.dto;

import com.ibms.backend.model.enums.JobStatus;
import jakarta.validation.constraints.NotNull;

public record JobStatusRequest(
        @NotNull(message = "Job status is required")
        JobStatus status
) {
}
