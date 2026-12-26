package com.ibms.backend.service;

import com.ibms.backend.dto.InterviewRequest;
import com.ibms.backend.dto.InterviewResponse;
import com.ibms.backend.dto.InterviewResultRequest;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Interview;
import com.ibms.backend.model.JobApplication;
import com.ibms.backend.model.enums.ApplicationStatus;
import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.model.enums.InterviewStatus;
import com.ibms.backend.repository.InterviewRepository;
import com.ibms.backend.repository.JobApplicationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationService jobApplicationService;
    private final JobApplicationRepository jobApplicationRepository;

    public InterviewService(
            InterviewRepository interviewRepository,
            JobApplicationService jobApplicationService,
            JobApplicationRepository jobApplicationRepository) {
        this.interviewRepository = interviewRepository;
        this.jobApplicationService = jobApplicationService;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviews(String keyword, InterviewResult result, Long jobId, Long candidateId) {
        List<Interview> list;
        if (candidateId != null) {
            list = interviewRepository.findByApplicationCandidateIdOrderByInterviewDateDescInterviewTimeDesc(candidateId);
        } else if (jobId != null) {
            list = interviewRepository.findByApplicationJobIdOrderByInterviewDateDescInterviewTimeDesc(jobId);
        } else if (result != null) {
            list = interviewRepository.findByInterviewResultOrderByInterviewDateDescInterviewTimeDesc(result);
        } else {
            list = interviewRepository.findAllByOrderByInterviewDateDescInterviewTimeDesc();
        }

        String cleanKeyword = keyword == null ? "" : keyword.trim().toLowerCase();
        return list.stream()
                .filter(i -> cleanKeyword.isEmpty()
                        || i.getApplication().getCandidate().getFullName().toLowerCase().contains(cleanKeyword)
                        || i.getApplication().getJob().getTitle().toLowerCase().contains(cleanKeyword)
                        || i.getInterviewerName().toLowerCase().contains(cleanKeyword))
                .map(InterviewResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InterviewResponse getInterviewById(Long id) {
        return InterviewResponse.from(findInterviewEntity(id));
    }

    @Transactional
    public InterviewResponse scheduleInterview(InterviewRequest request) {
        JobApplication application = resolveApplication(request);

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setInterviewDate(request.interviewDate());
        interview.setInterviewTime(request.interviewTime());
        interview.setInterviewerName(request.interviewerName().trim());
        interview.setInterviewerContact(trimToNull(request.interviewerContact()));
        interview.setInterviewStatus(InterviewStatus.SCHEDULED);
        interview.setInterviewResult(InterviewResult.PENDING);
        interview.setRemarks(trimToNull(request.remarks()));

        return InterviewResponse.from(interviewRepository.save(interview));
    }

    @Transactional
    public InterviewResponse updateInterviewResult(Long id, InterviewResultRequest request) {
        Interview interview = findInterviewEntity(id);
        InterviewResult result = request.interviewResult();
        interview.setInterviewResult(result);

        if (request.interviewStatus() != null) {
            interview.setInterviewStatus(request.interviewStatus());
        } else {
            // Automatically mark COMPLETED once a decision is recorded
            interview.setInterviewStatus(
                    result == InterviewResult.PENDING ? InterviewStatus.SCHEDULED : InterviewStatus.COMPLETED);
        }

        if (request.remarks() != null) {
            interview.setRemarks(trimToNull(request.remarks()));
        }

        // Sync outcome back to the linked job application so dashboard counts stay accurate
        JobApplication application = interview.getApplication();
        application.setStatus(mapResultToApplicationStatus(result));
        jobApplicationRepository.save(application);

        return InterviewResponse.from(interviewRepository.save(interview));
    }

    public Interview findInterviewEntity(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }

    private JobApplication resolveApplication(InterviewRequest request) {
        if (request.applicationId() != null) {
            return jobApplicationService.findApplicationEntity(request.applicationId());
        }
        if (request.candidateId() != null && request.jobId() != null) {
            return jobApplicationService.findOrCreateApplication(request.jobId(), request.candidateId());
        }
        throw new BadRequestException("Provide either applicationId or both candidateId and jobId.");
    }

    private ApplicationStatus mapResultToApplicationStatus(InterviewResult result) {
        return switch (result) {
            case SELECTED -> ApplicationStatus.SELECTED;
            case REJECTED -> ApplicationStatus.REJECTED;
            case ON_HOLD -> ApplicationStatus.ON_HOLD;
            case PENDING -> ApplicationStatus.APPLIED;
        };
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
