package com.ibms.backend.dto;

import com.ibms.backend.model.enums.ClientStatus;
import java.time.LocalDateTime;

public record ClientResponse(
        Long id,
        String companyName,
        String businessType,
        String address,
        String contactPerson,
        String contactPhone,
        String contactEmail,
        String businessRequirements,
        ClientStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
