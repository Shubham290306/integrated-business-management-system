package com.ibms.backend.dto;

import java.util.List;

public record CandidateDetailResponse(
        CandidateResponse candidate,
        List<ApplicationResponse> applications,
        List<InterviewResponse> interviews
) {
}
