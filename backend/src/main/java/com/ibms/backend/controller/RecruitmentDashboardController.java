package com.ibms.backend.controller;

import com.ibms.backend.dto.RecruitmentDashboardResponse;
import com.ibms.backend.service.RecruitmentDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recruitment/dashboard")
public class RecruitmentDashboardController {

    private final RecruitmentDashboardService dashboardService;

    public RecruitmentDashboardController(RecruitmentDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public RecruitmentDashboardResponse getDashboardSummary() {
        return dashboardService.getSummary();
    }
}
