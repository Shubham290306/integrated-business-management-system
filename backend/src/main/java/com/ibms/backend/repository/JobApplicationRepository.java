package com.ibms.backend.repository;

import com.ibms.backend.model.JobApplication;
import com.ibms.backend.model.enums.ApplicationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    boolean existsByJobId(Long jobId);

    boolean existsByCandidateId(Long candidateId);

    long countByStatus(ApplicationStatus status);

    @EntityGraph(attributePaths = {"job", "candidate"})
    List<JobApplication> findAllByOrderByAppliedAtDesc();

    @EntityGraph(attributePaths = {"job", "candidate"})
    List<JobApplication> findByCandidateIdOrderByAppliedAtDesc(Long candidateId);

    @EntityGraph(attributePaths = {"job", "candidate"})
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);
}
