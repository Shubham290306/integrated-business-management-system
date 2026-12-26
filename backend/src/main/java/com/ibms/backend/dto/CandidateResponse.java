package com.ibms.backend.dto;

import com.ibms.backend.model.Candidate;
import com.ibms.backend.model.CandidateSkill;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CandidateResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String qualification,
        BigDecimal experienceYears,
        List<String> skills,
        boolean hasResume,
        ResumeResponse resume,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CandidateResponse from(Candidate candidate, ResumeResponse resume) {
        List<String> skillNames = candidate.getSkills().stream()
                .map(CandidateSkill::getSkillName)
                .toList();
        return new CandidateResponse(
                candidate.getId(),
                candidate.getFullName(),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getQualification(),
                candidate.getExperienceYears(),
                skillNames,
                resume != null,
                resume,
                candidate.getCreatedAt(),
                candidate.getUpdatedAt()
        );
    }
}
