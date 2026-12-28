package com.ibms.backend.dto;

import jakarta.validation.constraints.NotNull;

public record LeadAssignRequest(
        @NotNull(message = "Assigned executive is required")
        Long assignedUserId
) {
}
