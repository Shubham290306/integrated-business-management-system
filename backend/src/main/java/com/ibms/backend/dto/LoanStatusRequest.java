package com.ibms.backend.dto;

import com.ibms.backend.model.enums.LoanStatus;
import jakarta.validation.constraints.NotNull;

public record LoanStatusRequest(
        @NotNull(message = "Status is required")
        LoanStatus status
) {
}
