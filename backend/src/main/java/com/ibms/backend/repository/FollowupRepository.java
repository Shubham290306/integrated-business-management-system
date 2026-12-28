package com.ibms.backend.repository;

import com.ibms.backend.model.Followup;
import com.ibms.backend.model.enums.FollowupStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowupRepository extends JpaRepository<Followup, Long> {

    List<Followup> findAllByOrderByFollowupDateAsc();

    List<Followup> findByLeadIdOrderByFollowupDateDescIdDesc(Long leadId);

    long countByStatusAndFollowupDateBefore(FollowupStatus status, LocalDate date);

    long countByStatusAndFollowupDateGreaterThanEqual(FollowupStatus status, LocalDate date);

    long countByStatus(FollowupStatus status);
}
