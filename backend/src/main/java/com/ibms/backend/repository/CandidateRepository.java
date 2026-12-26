package com.ibms.backend.repository;

import com.ibms.backend.model.Candidate;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            SELECT DISTINCT c FROM Candidate c
            LEFT JOIN c.skills s
            WHERE (
                :keyword IS NULL OR :keyword = ''
                OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(c.qualification, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(s.skillName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
              AND (
                :qualification IS NULL OR :qualification = ''
                OR LOWER(COALESCE(c.qualification, '')) LIKE LOWER(CONCAT('%', :qualification, '%'))
              )
              AND (
                :skill IS NULL OR :skill = ''
                OR EXISTS (
                  SELECT 1 FROM CandidateSkill cs
                  WHERE cs.candidate = c
                    AND LOWER(cs.skillName) LIKE LOWER(CONCAT('%', :skill, '%'))
                )
              )
              AND (:minExp IS NULL OR c.experienceYears >= :minExp)
              AND (:maxExp IS NULL OR c.experienceYears <= :maxExp)
            ORDER BY c.createdAt DESC, c.id DESC
            """)
    List<Candidate> searchCandidates(
            @Param("keyword") String keyword,
            @Param("qualification") String qualification,
            @Param("skill") String skill,
            @Param("minExp") BigDecimal minExp,
            @Param("maxExp") BigDecimal maxExp);
}
