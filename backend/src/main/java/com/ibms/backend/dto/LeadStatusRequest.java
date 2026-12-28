package com.ibms.backend.dto;

import com.ibms.backend.model.enums.LeadStatus;
import jakarta.validation.constraints.NotNull;

public record LeadStatusRequest(
        @NotNull(message = "Lead status is required")
        LeadStatus status
) {
}
