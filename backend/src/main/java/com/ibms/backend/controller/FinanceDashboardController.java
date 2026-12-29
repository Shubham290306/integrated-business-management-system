package com.ibms.backend.controller;

import com.ibms.backend.dto.FinanceDashboardResponse;
import com.ibms.backend.service.FinanceDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceDashboardController {

    private final FinanceDashboardService dashboardService;

    public FinanceDashboardController(FinanceDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public FinanceDashboardResponse getDashboard() {
        return dashboardService.getDashboard();
    }
}
