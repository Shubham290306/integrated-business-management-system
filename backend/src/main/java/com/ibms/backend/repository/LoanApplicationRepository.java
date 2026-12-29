package com.ibms.backend.repository;

import com.ibms.backend.model.LoanApplication;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.model.enums.LoanType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    @Query("""
            SELECT l FROM LoanApplication l
            WHERE (:status IS NULL OR l.status = :status)
              AND (:loanType IS NULL OR l.loanType = :loanType)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(l.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(l.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(l.purpose, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(l.city, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR l.mobile LIKE CONCAT('%', :keyword, '%'))
            ORDER BY l.updatedAt DESC, l.id DESC
            """)
    List<LoanApplication> search(
            @Param("status") LoanStatus status,
            @Param("loanType") LoanType loanType,
            @Param("keyword") String keyword);

    long countByStatus(LoanStatus status);

    List<LoanApplication> findTop5ByOrderByUpdatedAtDescIdDesc();
}
