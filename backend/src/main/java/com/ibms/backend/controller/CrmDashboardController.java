package com.ibms.backend.controller;

import com.ibms.backend.dto.CrmDashboardResponse;
import com.ibms.backend.dto.ExecutiveResponse;
import com.ibms.backend.service.CrmDashboardService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crm")
public class CrmDashboardController {

    private final CrmDashboardService crmDashboardService;

    public CrmDashboardController(CrmDashboardService crmDashboardService) {
        this.crmDashboardService = crmDashboardService;
    }

    @GetMapping("/dashboard")
    public CrmDashboardResponse getDashboard() {
        return crmDashboardService.getDashboard();
    }

    @GetMapping("/executives")
    public List<ExecutiveResponse> listExecutives() {
        return crmDashboardService.listExecutives();
    }
}
