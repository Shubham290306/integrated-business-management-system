package com.ibms.backend.repository;

import com.ibms.backend.model.CreditCardApplication;
import com.ibms.backend.model.enums.CreditCardStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CreditCardApplicationRepository extends JpaRepository<CreditCardApplication, Long> {

    @Query("""
            SELECT c FROM CreditCardApplication c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.requiredCard, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.city, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR c.mobile LIKE CONCAT('%', :keyword, '%'))
            ORDER BY c.updatedAt DESC, c.id DESC
            """)
    List<CreditCardApplication> search(
            @Param("status") CreditCardStatus status,
            @Param("keyword") String keyword);

    long countByStatus(CreditCardStatus status);

    List<CreditCardApplication> findTop5ByOrderByUpdatedAtDescIdDesc();
}
