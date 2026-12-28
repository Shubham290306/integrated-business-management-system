package com.ibms.backend.dto;

import com.ibms.backend.model.enums.FollowupStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record FollowupResponse(
        Long id,
        Long leadId,
        String leadName,
        Long assignedUserId,
        String assignedUserName,
        LocalDate followupDate,
        LocalDate nextFollowupDate,
        FollowupStatus status,
        String category,
        String remarks,
        LocalDateTime createdAt
) {
}
