package com.ibms.backend.service;

import com.ibms.backend.dto.CreditCardApplicationResponse;
import com.ibms.backend.dto.FinanceDashboardResponse;
import com.ibms.backend.dto.LoanApplicationResponse;
import com.ibms.backend.model.enums.CreditCardStatus;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.repository.CreditCardApplicationRepository;
import com.ibms.backend.repository.LoanApplicationRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FinanceDashboardService {

    private final CreditCardApplicationRepository creditCardRepository;
    private final LoanApplicationRepository loanRepository;
    private final CreditCardApplicationService creditCardService;
    private final LoanApplicationService loanService;

    public FinanceDashboardService(
            CreditCardApplicationRepository creditCardRepository,
            LoanApplicationRepository loanRepository,
            CreditCardApplicationService creditCardService,
            LoanApplicationService loanService) {
        this.creditCardRepository = creditCardRepository;
        this.loanRepository = loanRepository;
        this.creditCardService = creditCardService;
        this.loanService = loanService;
    }

    public FinanceDashboardResponse getDashboard() {
        long totalCreditCards = creditCardRepository.count();
        long totalLoans = loanRepository.count();

        Map<String, Long> creditCardsByStatus = new LinkedHashMap<>();
        for (CreditCardStatus status : CreditCardStatus.values()) {
            creditCardsByStatus.put(status.name(), creditCardRepository.countByStatus(status));
        }

        Map<String, Long> loansByStatus = new LinkedHashMap<>();
        for (LoanStatus status : LoanStatus.values()) {
            loansByStatus.put(status.name(), loanRepository.countByStatus(status));
        }

        long ccDocsPending = creditCardsByStatus.getOrDefault(CreditCardStatus.DOCUMENTS_PENDING.name(), 0L);
        long loanDocsPending = loansByStatus.getOrDefault(LoanStatus.DOCUMENTS_PENDING.name(), 0L);

        List<CreditCardApplicationResponse> recentCreditCards = creditCardRepository
                .findTop5ByOrderByUpdatedAtDescIdDesc()
                .stream()
                .map(creditCardService::toResponse)
                .toList();

        List<LoanApplicationResponse> recentLoans = loanRepository
                .findTop5ByOrderByUpdatedAtDescIdDesc()
                .stream()
                .map(loanService::toResponse)
                .toList();

        return new FinanceDashboardResponse(
                totalCreditCards,
                totalLoans,
                ccDocsPending,
                loanDocsPending,
                ccDocsPending + loanDocsPending,
                creditCardsByStatus,
                loansByStatus,
                recentCreditCards,
                recentLoans);
    }
}
