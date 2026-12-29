package com.ibms.backend.dto;

import java.util.List;
import java.util.Map;

public record FinanceDashboardResponse(
        long totalCreditCardApplications,
        long totalLoanApplications,
        long creditCardsDocumentsPending,
        long loansDocumentsPending,
        long totalApplicationsWithDocumentsPending,
        Map<String, Long> creditCardsByStatus,
        Map<String, Long> loansByStatus,
        List<CreditCardApplicationResponse> recentCreditCardApplications,
        List<LoanApplicationResponse> recentLoanApplications
) {
}
