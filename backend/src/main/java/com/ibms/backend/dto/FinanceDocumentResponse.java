package com.ibms.backend.dto;

import com.ibms.backend.model.enums.DocumentType;
import com.ibms.backend.model.enums.VerificationStatus;
import java.time.LocalDateTime;

public record FinanceDocumentResponse(
        Long id,
        String fileName,
        String fileType,
        DocumentType documentType,
        VerificationStatus verificationStatus,
        Long creditCardApplicationId,
        Long loanApplicationId,
        LocalDateTime uploadedAt
) {
}
