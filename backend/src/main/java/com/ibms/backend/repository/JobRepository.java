package com.ibms.backend.repository;

import com.ibms.backend.model.Job;
import com.ibms.backend.model.enums.JobStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    long countByStatus(JobStatus status);

    @Query("""
            SELECT j FROM Job j
            WHERE (:status IS NULL OR j.status = :status)
              AND (
                :keyword IS NULL OR :keyword = ''
                OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(j.location, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(j.qualification, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY j.createdAt DESC, j.id DESC
            """)
    List<Job> searchJobs(@Param("keyword") String keyword, @Param("status") JobStatus status);
}
