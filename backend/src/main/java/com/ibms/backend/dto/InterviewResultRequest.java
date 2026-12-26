package com.ibms.backend.dto;

import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.model.enums.InterviewStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InterviewResultRequest(
        @NotNull(message = "Interview result is required")
        InterviewResult interviewResult,

        InterviewStatus interviewStatus,

        @Size(max = 255, message = "Remarks must be at most 255 characters")
        String remarks
) {
}
