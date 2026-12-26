package com.ibms.backend.repository;

import com.ibms.backend.model.Interview;
import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.model.enums.InterviewStatus;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    long countByInterviewStatus(InterviewStatus interviewStatus);

    long countByInterviewResult(InterviewResult interviewResult);

    boolean existsByApplicationId(Long applicationId);

    @EntityGraph(attributePaths = {"application", "application.job", "application.candidate"})
    List<Interview> findAllByOrderByInterviewDateDescInterviewTimeDesc();

    @EntityGraph(attributePaths = {"application", "application.job", "application.candidate"})
    List<Interview> findByInterviewResultOrderByInterviewDateDescInterviewTimeDesc(InterviewResult interviewResult);

    @EntityGraph(attributePaths = {"application", "application.job", "application.candidate"})
    List<Interview> findByApplicationCandidateIdOrderByInterviewDateDescInterviewTimeDesc(Long candidateId);

    @EntityGraph(attributePaths = {"application", "application.job", "application.candidate"})
    List<Interview> findByApplicationJobIdOrderByInterviewDateDescInterviewTimeDesc(Long jobId);

    @EntityGraph(attributePaths = {"application", "application.job", "application.candidate"})
    List<Interview> findTop5ByInterviewStatusOrderByInterviewDateAscInterviewTimeAsc(InterviewStatus interviewStatus);
}
