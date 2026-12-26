package com.ibms.backend.dto;

import com.ibms.backend.model.Interview;
import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.model.enums.InterviewStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record InterviewResponse(
        Long id,
        Long applicationId,
        Long jobId,
        String jobTitle,
        Long candidateId,
        String candidateName,
        String candidateEmail,
        LocalDate interviewDate,
        LocalTime interviewTime,
        String interviewerName,
        String interviewerContact,
        InterviewStatus interviewStatus,
        InterviewResult interviewResult,
        String remarks,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static InterviewResponse from(Interview interview) {
        return new InterviewResponse(
                interview.getId(),
                interview.getApplication().getId(),
                interview.getApplication().getJob().getId(),
                interview.getApplication().getJob().getTitle(),
                interview.getApplication().getCandidate().getId(),
                interview.getApplication().getCandidate().getFullName(),
                interview.getApplication().getCandidate().getEmail(),
                interview.getInterviewDate(),
                interview.getInterviewTime(),
                interview.getInterviewerName(),
                interview.getInterviewerContact(),
                interview.getInterviewStatus(),
                interview.getInterviewResult(),
                interview.getRemarks(),
                interview.getCreatedAt(),
                interview.getUpdatedAt()
        );
    }
}
