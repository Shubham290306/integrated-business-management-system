package com.ibms.backend.dto;

import com.ibms.backend.model.Document;
import com.ibms.backend.model.enums.VerificationStatus;
import java.time.LocalDateTime;

public record ResumeResponse(
        Long documentId,
        String fileName,
        String fileType,
        VerificationStatus verificationStatus,
        LocalDateTime uploadedAt,
        String downloadUrl
) {
    public static ResumeResponse from(Document doc, Long candidateId) {
        return new ResumeResponse(
                doc.getId(),
                doc.getFileName(),
                doc.getFileType(),
                doc.getVerificationStatus(),
                doc.getUploadedAt(),
                "/api/candidates/" + candidateId + "/resume"
        );
    }
}
