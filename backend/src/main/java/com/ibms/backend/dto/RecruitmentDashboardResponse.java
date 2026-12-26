package com.ibms.backend.dto;

import java.util.List;
import java.util.Map;

public record RecruitmentDashboardResponse(
        long totalJobs,
        long openJobs,
        long totalCandidates,
        long interviewsScheduled,
        long interviewsCompleted,
        long selectedCandidates,
        long pendingApplications,
        Map<String, Long> resultBreakdown,
        List<InterviewResponse> upcomingInterviews
) {
}
