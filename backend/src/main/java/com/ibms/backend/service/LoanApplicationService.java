package com.ibms.backend.service;

import com.ibms.backend.dto.LoanApplicationRequest;
import com.ibms.backend.dto.LoanApplicationResponse;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.LoanApplication;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.model.enums.LoanType;
import com.ibms.backend.repository.DocumentRepository;
import com.ibms.backend.repository.LoanApplicationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanApplicationService {

    private final LoanApplicationRepository repository;
    private final DocumentRepository documentRepository;
    private final FinanceDocumentService financeDocumentService;

    public LoanApplicationService(
            LoanApplicationRepository repository,
            DocumentRepository documentRepository,
            FinanceDocumentService financeDocumentService) {
        this.repository = repository;
        this.documentRepository = documentRepository;
        this.financeDocumentService = financeDocumentService;
    }

    public List<LoanApplicationResponse> list(LoanStatus status, LoanType loanType, String keyword) {
        String trimmed = keyword == null ? null : keyword.trim();
        return repository.search(status, loanType, trimmed).stream()
                .map(this::toResponse)
                .toList();
    }

    public LoanApplicationResponse get(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public LoanApplicationResponse create(LoanApplicationRequest request) {
        LoanApplication entity = new LoanApplication();
        applyRequest(entity, request);
        entity.setStatus(request.status() != null ? request.status() : LoanStatus.NEW_ENQUIRY);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public LoanApplicationResponse update(Long id, LoanApplicationRequest request) {
        LoanApplication entity = findOrThrow(id);
        applyRequest(entity, request);
        if (request.status() != null) {
            entity.setStatus(request.status());
        }
        return toResponse(repository.save(entity));
    }

    @Transactional
    public LoanApplicationResponse updateStatus(Long id, LoanStatus status) {
        LoanApplication entity = findOrThrow(id);
        entity.setStatus(status);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        LoanApplication entity = findOrThrow(id);
        financeDocumentService.deleteAllForLoan(id);
        repository.delete(entity);
    }

    public LoanApplication findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with id: " + id));
    }

    public LoanApplicationResponse toResponse(LoanApplication entity) {
        long docCount = documentRepository.countByLoanApplicationId(entity.getId());
        return new LoanApplicationResponse(
                entity.getId(),
                entity.getCustomerName(),
                entity.getMobile(),
                entity.getEmail(),
                entity.getLoanType(),
                entity.getEmploymentType(),
                entity.getMonthlyIncome(),
                entity.getLoanAmount(),
                entity.getPurpose(),
                entity.getCity(),
                entity.getStatus(),
                docCount,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private void applyRequest(LoanApplication entity, LoanApplicationRequest request) {
        entity.setCustomerName(request.customerName().trim());
        entity.setMobile(request.mobile().trim());
        entity.setEmail(blankToNull(request.email()));
        entity.setLoanType(request.loanType());
        entity.setEmploymentType(request.employmentType());
        entity.setMonthlyIncome(request.monthlyIncome());
        entity.setLoanAmount(request.loanAmount());
        entity.setPurpose(request.purpose().trim());
        entity.setCity(blankToNull(request.city()));
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
