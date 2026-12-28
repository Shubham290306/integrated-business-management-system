package com.ibms.backend.repository;

import com.ibms.backend.model.Lead;
import com.ibms.backend.model.enums.LeadStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findAllByOrderByCreatedAtDesc();

    List<Lead> findByClientIdOrderByCreatedAtDesc(Long clientId);

    long countByStatus(LeadStatus status);

    long countByStatusIn(Collection<LeadStatus> statuses);
}
