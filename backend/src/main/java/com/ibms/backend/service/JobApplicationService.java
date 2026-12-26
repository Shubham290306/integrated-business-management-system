package com.ibms.backend.service;

import com.ibms.backend.dto.ApplicationRequest;
import com.ibms.backend.dto.ApplicationResponse;
import com.ibms.backend.exception.DuplicateResourceException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Candidate;
import com.ibms.backend.model.Job;
import com.ibms.backend.model.JobApplication;
import com.ibms.backend.model.enums.ApplicationStatus;
import com.ibms.backend.repository.JobApplicationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final JobService jobService;
    private final CandidateService candidateService;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            JobService jobService,
            CandidateService candidateService) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.jobService = jobService;
        this.candidateService = candidateService;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplications(Long jobId, Long candidateId) {
        List<JobApplication> list;
        if (jobId != null) {
            list = jobApplicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
        } else if (candidateId != null) {
            list = jobApplicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidateId);
        } else {
            list = jobApplicationRepository.findAllByOrderByAppliedAtDesc();
        }
        return list.stream().map(ApplicationResponse::from).toList();
    }

    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request) {
        if (jobApplicationRepository.findByJobIdAndCandidateId(request.jobId(), request.candidateId()).isPresent()) {
            throw new DuplicateResourceException("This candidate has already applied for the selected job.");
        }
        Job job = jobService.findJobEntity(request.jobId());
        Candidate candidate = candidateService.findCandidateEntity(request.candidateId());

        JobApplication app = new JobApplication();
        app.setJob(job);
        app.setCandidate(candidate);
        app.setStatus(ApplicationStatus.APPLIED);

        return ApplicationResponse.from(jobApplicationRepository.save(app));
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(Long id, ApplicationStatus status) {
        JobApplication application = findApplicationEntity(id);
        application.setStatus(status);
        return ApplicationResponse.from(jobApplicationRepository.save(application));
    }

    @Transactional
    public JobApplication findOrCreateApplication(Long jobId, Long candidateId) {
        return jobApplicationRepository.findByJobIdAndCandidateId(jobId, candidateId)
                .orElseGet(() -> {
                    Job job = jobService.findJobEntity(jobId);
                    Candidate candidate = candidateService.findCandidateEntity(candidateId);
                    JobApplication app = new JobApplication();
                    app.setJob(job);
                    app.setCandidate(candidate);
                    app.setStatus(ApplicationStatus.APPLIED);
                    return jobApplicationRepository.save(app);
                });
    }

    public JobApplication findApplicationEntity(Long id) {
        return jobApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + id));
    }
}
