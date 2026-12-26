package com.ibms.backend.service;

import com.ibms.backend.dto.InterviewResponse;
import com.ibms.backend.dto.RecruitmentDashboardResponse;
import com.ibms.backend.model.enums.ApplicationStatus;
import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.model.enums.InterviewStatus;
import com.ibms.backend.model.enums.JobStatus;
import com.ibms.backend.repository.CandidateRepository;
import com.ibms.backend.repository.InterviewRepository;
import com.ibms.backend.repository.JobApplicationRepository;
import com.ibms.backend.repository.JobRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Computes live recruitment metrics directly from the MySQL tables.
 */
@Service
public class RecruitmentDashboardService {

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;

    public RecruitmentDashboardService(
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            JobApplicationRepository jobApplicationRepository,
            InterviewRepository interviewRepository) {
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.interviewRepository = interviewRepository;
    }

    @Transactional(readOnly = true)
    public RecruitmentDashboardResponse getSummary() {
        long totalJobs = jobRepository.count();
        long openJobs = jobRepository.countByStatus(JobStatus.OPEN);
        long totalCandidates = candidateRepository.count();
        long interviewsScheduled = interviewRepository.countByInterviewStatus(InterviewStatus.SCHEDULED);
        long interviewsCompleted = interviewRepository.countByInterviewStatus(InterviewStatus.COMPLETED);
        long selectedCandidates = jobApplicationRepository.countByStatus(ApplicationStatus.SELECTED);
        long pendingApplications = jobApplicationRepository.countByStatus(ApplicationStatus.APPLIED);

        Map<String, Long> resultBreakdown = new LinkedHashMap<>();
        resultBreakdown.put("SELECTED", interviewRepository.countByInterviewResult(InterviewResult.SELECTED));
        resultBreakdown.put("REJECTED", interviewRepository.countByInterviewResult(InterviewResult.REJECTED));
        resultBreakdown.put("ON_HOLD", interviewRepository.countByInterviewResult(InterviewResult.ON_HOLD));
        resultBreakdown.put("PENDING", interviewRepository.countByInterviewResult(InterviewResult.PENDING));

        List<InterviewResponse> upcomingInterviews = interviewRepository
                .findTop5ByInterviewStatusOrderByInterviewDateAscInterviewTimeAsc(InterviewStatus.SCHEDULED)
                .stream()
                .map(InterviewResponse::from)
                .toList();

        return new RecruitmentDashboardResponse(
                totalJobs,
                openJobs,
                totalCandidates,
                interviewsScheduled,
                interviewsCompleted,
                selectedCandidates,
                pendingApplications,
                resultBreakdown,
                upcomingInterviews
        );
    }
}
