package com.ibms.backend.service;

import com.ibms.backend.dto.JobRequest;
import com.ibms.backend.dto.JobResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Job;
import com.ibms.backend.model.enums.JobStatus;
import com.ibms.backend.repository.JobApplicationRepository;
import com.ibms.backend.repository.JobRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public JobService(JobRepository jobRepository, JobApplicationRepository jobApplicationRepository) {
        this.jobRepository = jobRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs(String keyword, JobStatus status) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        return jobRepository.searchJobs(cleanKeyword, status).stream()
                .map(JobResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = findJobEntity(id);
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse createJob(JobRequest request) {
        validateSalaryRange(request.salaryMin(), request.salaryMax());
        Job job = new Job();
        applyRequestToEntity(request, job);
        if (job.getStatus() == null) {
            job.setStatus(JobStatus.OPEN);
        }
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        validateSalaryRange(request.salaryMin(), request.salaryMax());
        Job job = findJobEntity(id);
        applyRequestToEntity(request, job);
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJobStatus(Long id, JobStatus status) {
        Job job = findJobEntity(id);
        job.setStatus(status);
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Long id) {
        Job job = findJobEntity(id);
        if (jobApplicationRepository.existsByJobId(id)) {
            throw new BadRequestException(
                    "Cannot delete this job because candidates have already applied. Change its status to CLOSED instead.");
        }
        jobRepository.delete(job);
    }

    public Job findJobEntity(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    private void applyRequestToEntity(JobRequest request, Job job) {
        job.setTitle(request.title().trim());
        job.setDescription(trimToNull(request.description()));
        job.setQualification(trimToNull(request.qualification()));
        job.setRequiredExperience(trimToNull(request.requiredExperience()));
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setLocation(trimToNull(request.location()));
        if (request.status() != null) {
            job.setStatus(request.status());
        }
    }

    private void validateSalaryRange(BigDecimal salaryMin, BigDecimal salaryMax) {
        if (salaryMin != null && salaryMax != null && salaryMax.compareTo(salaryMin) < 0) {
            throw new BadRequestException("Maximum salary must be greater than or equal to minimum salary.");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
