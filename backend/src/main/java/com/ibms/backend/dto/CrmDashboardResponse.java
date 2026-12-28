package com.ibms.backend.dto;

import java.util.List;

public record CrmDashboardResponse(
        long totalLeads,
        long activeLeads,
        long convertedLeads,
        long lostLeads,
        long pendingFollowups,
        long upcomingFollowups,
        long completedFollowups,
        long totalClients,
        long activeClients,
        long inactiveClients,
        List<FollowupResponse> pendingFollowupList
) {
}
