package com.ibms.backend.repository;

import com.ibms.backend.model.Document;
import com.ibms.backend.model.enums.DocumentType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findFirstByCandidateIdAndDocumentTypeOrderByUploadedAtDesc(
            Long candidateId, DocumentType documentType);

    List<Document> findByCandidateIdAndDocumentType(Long candidateId, DocumentType documentType);

    List<Document> findByCreditCardApplicationIdOrderByUploadedAtDesc(Long creditCardApplicationId);

    List<Document> findByLoanApplicationIdOrderByUploadedAtDesc(Long loanApplicationId);

    long countByCreditCardApplicationId(Long creditCardApplicationId);

    long countByLoanApplicationId(Long loanApplicationId);
}
