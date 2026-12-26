package com.ibms.backend.repository;

import com.ibms.backend.model.CandidateSkill;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, Long> {

    List<CandidateSkill> findByCandidateId(Long candidateId);
}
