package com.ibms.backend.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicationRequest(
        @NotNull(message = "Job ID is required")
        Long jobId,

        @NotNull(message = "Candidate ID is required")
        Long candidateId
) {
}
