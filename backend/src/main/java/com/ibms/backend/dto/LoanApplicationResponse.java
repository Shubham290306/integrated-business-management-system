package com.ibms.backend.dto;

import com.ibms.backend.model.enums.EmploymentType;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.model.enums.LoanType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationResponse(
        Long id,
        String customerName,
        String mobile,
        String email,
        LoanType loanType,
        EmploymentType employmentType,
        BigDecimal monthlyIncome,
        BigDecimal loanAmount,
        String purpose,
        String city,
        LoanStatus status,
        long documentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
