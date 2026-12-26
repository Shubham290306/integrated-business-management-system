package com.ibms.backend.dto;

import com.ibms.backend.model.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusRequest(
        @NotNull(message = "Application status is required")
        ApplicationStatus status
) {
}
