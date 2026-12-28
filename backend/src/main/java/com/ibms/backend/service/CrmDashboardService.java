package com.ibms.backend.service;

import com.ibms.backend.dto.CrmDashboardResponse;
import com.ibms.backend.dto.ExecutiveResponse;
import com.ibms.backend.dto.FollowupResponse;
import com.ibms.backend.model.enums.ClientStatus;
import com.ibms.backend.model.enums.FollowupStatus;
import com.ibms.backend.model.enums.LeadStatus;
import com.ibms.backend.repository.ClientRepository;
import com.ibms.backend.repository.FollowupRepository;
import com.ibms.backend.repository.LeadRepository;
import com.ibms.backend.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrmDashboardService {

    private final LeadRepository leadRepository;
    private final ClientRepository clientRepository;
    private final FollowupRepository followupRepository;
    private final FollowupService followupService;
    private final UserRepository userRepository;

    public CrmDashboardService(
            LeadRepository leadRepository,
            ClientRepository clientRepository,
            FollowupRepository followupRepository,
            FollowupService followupService,
            UserRepository userRepository) {
        this.leadRepository = leadRepository;
        this.clientRepository = clientRepository;
        this.followupRepository = followupRepository;
        this.followupService = followupService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CrmDashboardResponse getDashboard() {
        LocalDate today = LocalDate.now();

        long totalLeads = leadRepository.count();
        long activeLeads = leadRepository.countByStatusIn(List.of(LeadStatus.NEW, LeadStatus.IN_PROGRESS));
        long convertedLeads = leadRepository.countByStatus(LeadStatus.CONVERTED);
        long lostLeads = leadRepository.countByStatus(LeadStatus.LOST);

        long pendingFollowups = followupRepository.countByStatusAndFollowupDateBefore(FollowupStatus.SCHEDULED, today);
        long upcomingFollowups = followupRepository.countByStatusAndFollowupDateGreaterThanEqual(FollowupStatus.SCHEDULED, today);
        long completedFollowups = followupRepository.countByStatus(FollowupStatus.COMPLETED);

        long totalClients = clientRepository.count();
        long activeClients = clientRepository.countByStatus(ClientStatus.ACTIVE);
        long inactiveClients = clientRepository.countByStatus(ClientStatus.INACTIVE);

        List<FollowupResponse> pendingList = followupService.listFollowups("PENDING", null);

        return new CrmDashboardResponse(
                totalLeads,
                activeLeads,
                convertedLeads,
                lostLeads,
                pendingFollowups,
                upcomingFollowups,
                completedFollowups,
                totalClients,
                activeClients,
                inactiveClients,
                pendingList
        );
    }

    @Transactional(readOnly = true)
    public List<ExecutiveResponse> listExecutives() {
        return userRepository.findByIsActiveTrueOrderByFullNameAsc().stream()
                .map(user -> new ExecutiveResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole().getName()))
                .toList();
    }
}
