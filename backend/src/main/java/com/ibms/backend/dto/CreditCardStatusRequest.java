package com.ibms.backend.dto;

import com.ibms.backend.model.enums.CreditCardStatus;
import jakarta.validation.constraints.NotNull;

public record CreditCardStatusRequest(
        @NotNull(message = "Status is required")
        CreditCardStatus status
) {
}
