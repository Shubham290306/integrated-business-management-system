package com.ibms.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record FollowupRequest(
        @NotNull(message = "Lead is required")
        Long leadId,

        Long assignedUserId,

        @NotNull(message = "Follow-up date is required")
        LocalDate followupDate,

        LocalDate nextFollowupDate,

        @Size(max = 500, message = "Remarks must be at most 500 characters")
        String remarks
) {
}
