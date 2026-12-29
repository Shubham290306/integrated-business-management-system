package com.ibms.backend.dto;

import com.ibms.backend.model.enums.CreditCardStatus;
import com.ibms.backend.model.enums.EmploymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreditCardApplicationResponse(
        Long id,
        String customerName,
        String mobile,
        String email,
        EmploymentType employmentType,
        BigDecimal monthlyIncome,
        String city,
        String requiredCard,
        CreditCardStatus status,
        long documentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
