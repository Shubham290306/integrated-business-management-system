package com.ibms.backend.dto;

import com.ibms.backend.model.enums.LeadStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeadResponse(
        Long id,
        Long clientId,
        String clientCompanyName,
        String leadName,
        String contactPerson,
        String phone,
        String email,
        String leadSource,
        String productService,
        LeadStatus status,
        Long assignedUserId,
        String assignedUserName,
        String remarks,
        LocalDate nextFollowupDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
