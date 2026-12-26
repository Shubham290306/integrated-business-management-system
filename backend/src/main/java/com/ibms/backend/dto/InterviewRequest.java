package com.ibms.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Supports scheduling an interview either by an existing applicationId
 * OR by candidateId + jobId (creating the job_applications link if needed).
 */
public record InterviewRequest(
        Long applicationId,
        Long candidateId,
        Long jobId,

        @NotNull(message = "Interview date is required")
        @FutureOrPresent(message = "Interview date cannot be in the past")
        LocalDate interviewDate,

        @NotNull(message = "Interview time is required")
        LocalTime interviewTime,

        @NotBlank(message = "Interviewer name is required")
        @Pattern(regexp = "^[A-Za-z].*", message = "Interviewer name cannot start with a number or special character")
        @Size(max = 100, message = "Interviewer name must be at most 100 characters")
        String interviewerName,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        @Size(max = 100, message = "Interviewer contact must be at most 100 characters")
        String interviewerContact,

        @Size(max = 255, message = "Remarks must be at most 255 characters")
        String remarks
) {
}
