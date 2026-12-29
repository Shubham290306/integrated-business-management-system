package com.ibms.backend.dto;

import com.ibms.backend.model.enums.VerificationStatus;
import jakarta.validation.constraints.NotNull;

public record DocumentVerificationRequest(
        @NotNull(message = "Verification status is required")
        VerificationStatus verificationStatus
) {
}
