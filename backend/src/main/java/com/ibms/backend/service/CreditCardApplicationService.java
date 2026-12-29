package com.ibms.backend.service;

import com.ibms.backend.dto.CreditCardApplicationRequest;
import com.ibms.backend.dto.CreditCardApplicationResponse;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.CreditCardApplication;
import com.ibms.backend.model.enums.CreditCardStatus;
import com.ibms.backend.repository.CreditCardApplicationRepository;
import com.ibms.backend.repository.DocumentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditCardApplicationService {

    private final CreditCardApplicationRepository repository;
    private final DocumentRepository documentRepository;
    private final FinanceDocumentService financeDocumentService;

    public CreditCardApplicationService(
            CreditCardApplicationRepository repository,
            DocumentRepository documentRepository,
            FinanceDocumentService financeDocumentService) {
        this.repository = repository;
        this.documentRepository = documentRepository;
        this.financeDocumentService = financeDocumentService;
    }

    public List<CreditCardApplicationResponse> list(CreditCardStatus status, String keyword) {
        String trimmed = keyword == null ? null : keyword.trim();
        return repository.search(status, trimmed).stream()
                .map(this::toResponse)
                .toList();
    }

    public CreditCardApplicationResponse get(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public CreditCardApplicationResponse create(CreditCardApplicationRequest request) {
        CreditCardApplication entity = new CreditCardApplication();
        applyRequest(entity, request);
        entity.setStatus(request.status() != null ? request.status() : CreditCardStatus.NEW);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CreditCardApplicationResponse update(Long id, CreditCardApplicationRequest request) {
        CreditCardApplication entity = findOrThrow(id);
        applyRequest(entity, request);
        if (request.status() != null) {
            entity.setStatus(request.status());
        }
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CreditCardApplicationResponse updateStatus(Long id, CreditCardStatus status) {
        CreditCardApplication entity = findOrThrow(id);
        entity.setStatus(status);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        CreditCardApplication entity = findOrThrow(id);
        financeDocumentService.deleteAllForCreditCard(id);
        repository.delete(entity);
    }

    public CreditCardApplication findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit card application not found with id: " + id));
    }

    public CreditCardApplicationResponse toResponse(CreditCardApplication entity) {
        long docCount = documentRepository.countByCreditCardApplicationId(entity.getId());
        return new CreditCardApplicationResponse(
                entity.getId(),
                entity.getCustomerName(),
                entity.getMobile(),
                entity.getEmail(),
                entity.getEmploymentType(),
                entity.getMonthlyIncome(),
                entity.getCity(),
                entity.getRequiredCard(),
                entity.getStatus(),
                docCount,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private void applyRequest(CreditCardApplication entity, CreditCardApplicationRequest request) {
        entity.setCustomerName(request.customerName().trim());
        entity.setMobile(request.mobile().trim());
        entity.setEmail(blankToNull(request.email()));
        entity.setEmploymentType(request.employmentType());
        entity.setMonthlyIncome(request.monthlyIncome());
        entity.setCity(blankToNull(request.city()));
        entity.setRequiredCard(request.requiredCard().trim());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
