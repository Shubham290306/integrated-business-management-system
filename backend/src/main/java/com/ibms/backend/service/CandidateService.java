package com.ibms.backend.service;

import com.ibms.backend.dto.ApplicationResponse;
import com.ibms.backend.dto.CandidateDetailResponse;
import com.ibms.backend.dto.CandidateRequest;
import com.ibms.backend.dto.CandidateResponse;
import com.ibms.backend.dto.InterviewResponse;
import com.ibms.backend.dto.ResumeResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.DuplicateResourceException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Candidate;
import com.ibms.backend.model.CandidateSkill;
import com.ibms.backend.repository.CandidateRepository;
import com.ibms.backend.repository.InterviewRepository;
import com.ibms.backend.repository.JobApplicationRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;
    private final ResumeStorageService resumeStorageService;

    public CandidateService(
            CandidateRepository candidateRepository,
            JobApplicationRepository jobApplicationRepository,
            InterviewRepository interviewRepository,
            ResumeStorageService resumeStorageService) {
        this.candidateRepository = candidateRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.interviewRepository = interviewRepository;
        this.resumeStorageService = resumeStorageService;
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> searchCandidates(
            String keyword,
            String qualification,
            String skill,
            BigDecimal minExperience,
            BigDecimal maxExperience) {
        List<Candidate> candidates = candidateRepository.searchCandidates(
                trimToNull(keyword),
                trimToNull(qualification),
                trimToNull(skill),
                minExperience,
                maxExperience);

        return candidates.stream()
                .map(candidate -> CandidateResponse.from(
                        candidate, resumeStorageService.getLatestResumeMetadata(candidate.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateDetailResponse getCandidateDetail(Long id) {
        Candidate candidate = findCandidateEntity(id);
        ResumeResponse resume = resumeStorageService.getLatestResumeMetadata(id);
        CandidateResponse candidateDto = CandidateResponse.from(candidate, resume);

        List<ApplicationResponse> applications = jobApplicationRepository
                .findByCandidateIdOrderByAppliedAtDesc(id)
                .stream()
                .map(ApplicationResponse::from)
                .toList();

        List<InterviewResponse> interviews = interviewRepository
                .findByApplicationCandidateIdOrderByInterviewDateDescInterviewTimeDesc(id)
                .stream()
                .map(InterviewResponse::from)
                .toList();

        return new CandidateDetailResponse(candidateDto, applications, interviews);
    }

    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request) {
        String cleanEmail = request.email().trim();
        if (candidateRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new DuplicateResourceException("A candidate with this email already exists: " + cleanEmail);
        }

        Candidate candidate = new Candidate();
        applyRequestToEntity(request, candidate);
        Candidate saved = candidateRepository.save(candidate);
        syncSkills(saved, request.skills());
        return CandidateResponse.from(candidateRepository.save(saved), null);
    }

    @Transactional
    public CandidateResponse updateCandidate(Long id, CandidateRequest request) {
        Candidate candidate = findCandidateEntity(id);
        String cleanEmail = request.email().trim();
        if (candidateRepository.existsByEmailIgnoreCaseAndIdNot(cleanEmail, id)) {
            throw new DuplicateResourceException("Another candidate already uses email: " + cleanEmail);
        }

        applyRequestToEntity(request, candidate);
        // Clear existing skills and flush before inserting new ones to satisfy uq_candidate_skill
        candidate.getSkills().clear();
        candidateRepository.saveAndFlush(candidate);
        syncSkills(candidate, request.skills());

        Candidate updated = candidateRepository.save(candidate);
        ResumeResponse resume = resumeStorageService.getLatestResumeMetadata(id);
        return CandidateResponse.from(updated, resume);
    }

    @Transactional
    public ResumeResponse uploadResume(Long candidateId, MultipartFile file) {
        Candidate candidate = findCandidateEntity(candidateId);
        return resumeStorageService.storeResume(candidate, file);
    }

    @Transactional(readOnly = true)
    public ResumeStorageService.LoadedResume loadResume(Long candidateId) {
        findCandidateEntity(candidateId);
        return resumeStorageService.loadResumeFile(candidateId);
    }

    @Transactional
    public void deleteCandidate(Long id) {
        Candidate candidate = findCandidateEntity(id);
        if (jobApplicationRepository.existsByCandidateId(id)) {
            throw new BadRequestException(
                    "Cannot delete this candidate because they already have job applications or interviews.");
        }
        resumeStorageService.deleteCandidateResumes(id);
        candidateRepository.delete(candidate);
    }

    public Candidate findCandidateEntity(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));
    }

    private void applyRequestToEntity(CandidateRequest request, Candidate candidate) {
        candidate.setFullName(request.fullName().trim());
        candidate.setEmail(request.email().trim());
        candidate.setPhone(trimToNull(request.phone()));
        candidate.setQualification(trimToNull(request.qualification()));
        candidate.setExperienceYears(request.experienceYears());
    }

    private void syncSkills(Candidate candidate, List<String> rawSkills) {
        if (rawSkills == null) {
            return;
        }
        // Deduplicate skills case-insensitively while preserving the user's casing
        Map<String, String> uniqueSkills = new LinkedHashMap<>();
        for (String skill : rawSkills) {
            if (skill == null) {
                continue;
            }
            String trimmed = skill.trim();
            if (!trimmed.isEmpty() && trimmed.length() <= 60) {
                uniqueSkills.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }
        for (String skillName : uniqueSkills.values()) {
            candidate.getSkills().add(new CandidateSkill(candidate, skillName));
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
