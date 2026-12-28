package com.ibms.backend.service;

import com.ibms.backend.dto.LeadRequest;
import com.ibms.backend.dto.LeadResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Client;
import com.ibms.backend.model.Followup;
import com.ibms.backend.model.Lead;
import com.ibms.backend.model.User;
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
public class LeadService {

    private final LeadRepository leadRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final FollowupRepository followupRepository;

    public LeadService(
            LeadRepository leadRepository,
            ClientRepository clientRepository,
            UserRepository userRepository,
            FollowupRepository followupRepository) {
        this.leadRepository = leadRepository;
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.followupRepository = followupRepository;
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> listLeads(LeadStatus status, String keyword) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        return leadRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(lead -> status == null || lead.getStatus() == status)
                .filter(lead -> search.isEmpty()
                        || lead.getLeadName().toLowerCase().contains(search)
                        || (lead.getLeadSource() != null && lead.getLeadSource().toLowerCase().contains(search))
                        || (lead.getProductService() != null && lead.getProductService().toLowerCase().contains(search)))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> listLeadsByClient(Long clientId) {
        return leadRepository.findByClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeadResponse getLead(Long id) {
        return toResponse(findLeadOrThrow(id));
    }

    @Transactional
    public LeadResponse createLead(LeadRequest request) {
        Lead lead = new Lead();
        applyRequest(lead, request);
        Lead saved = leadRepository.save(lead);

        // If an initial follow-up date was provided on lead creation, record it as SCHEDULED.
        if (request.followupDate() != null) {
            Followup followup = new Followup();
            followup.setLead(saved);
            followup.setAssignedUser(saved.getAssignedUser());
            followup.setFollowupDate(request.followupDate());
            followup.setStatus(FollowupStatus.SCHEDULED);
            followup.setRemarks("Initial follow-up scheduled");
            followupRepository.save(followup);
        }

        return toResponse(saved);
    }

    @Transactional
    public LeadResponse updateLead(Long id, LeadRequest request) {
        Lead lead = findLeadOrThrow(id);
        applyRequest(lead, request);
        return toResponse(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponse updateStatus(Long id, LeadStatus status) {
        Lead lead = findLeadOrThrow(id);
        if (status == LeadStatus.CONVERTED && lead.getClient() == null) {
            // Ensure conversion via status also links a Client record.
            lead.setClient(createClientFromLead(lead));
        }
        lead.setStatus(status);
        return toResponse(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponse assignExecutive(Long id, Long assignedUserId) {
        Lead lead = findLeadOrThrow(id);
        User executive = findUserOrThrow(assignedUserId);
        lead.setAssignedUser(executive);
        return toResponse(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponse convertToClient(Long id) {
        Lead lead = findLeadOrThrow(id);
        if (lead.getStatus() == LeadStatus.CONVERTED && lead.getClient() != null) {
            throw new BadRequestException("Lead is already converted to a client.");
        }
        if (lead.getStatus() == LeadStatus.LOST) {
            throw new BadRequestException("Cannot convert a LOST lead. Change status first.");
        }
        if (lead.getClient() == null) {
            lead.setClient(createClientFromLead(lead));
        }
        lead.setStatus(LeadStatus.CONVERTED);
        return toResponse(leadRepository.save(lead));
    }

    @Transactional
    public void deleteLead(Long id) {
        Lead lead = findLeadOrThrow(id);
        leadRepository.delete(lead);
    }

    public Lead findLeadOrThrow(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + id));
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Executive user not found with id: " + userId));
    }

    private Client createClientFromLead(Lead lead) {
        Client client = new Client();
        client.setCompanyName(lead.getLeadName());
        client.setContactPerson(
                lead.getContactPerson() != null && !lead.getContactPerson().isBlank()
                        ? lead.getContactPerson()
                        : lead.getLeadName());
        client.setContactPhone(lead.getPhone());
        client.setContactEmail(lead.getEmail());
        client.setBusinessRequirements(lead.getProductService());
        client.setStatus(ClientStatus.ACTIVE);
        return clientRepository.save(client);
    }

    private void applyRequest(Lead lead, LeadRequest request) {
        lead.setLeadName(request.leadName().trim());
        lead.setContactPerson(trimToNull(request.contactPerson()));
        lead.setPhone(trimToNull(request.phone()));
        lead.setEmail(trimToNull(request.email()));
        lead.setLeadSource(request.leadSource().trim());
        lead.setProductService(request.productService().trim());
        lead.setStatus(request.status() != null ? request.status() : LeadStatus.NEW);
        lead.setRemarks(trimToNull(request.remarks()));
        if (request.assignedUserId() != null) {
            lead.setAssignedUser(findUserOrThrow(request.assignedUserId()));
        } else {
            lead.setAssignedUser(null);
        }
    }

    private LeadResponse toResponse(Lead lead) {
        LocalDate nextFollowup = followupRepository.findByLeadIdOrderByFollowupDateDescIdDesc(lead.getId())
                .stream()
                .filter(f -> f.getStatus() == FollowupStatus.SCHEDULED)
                .map(Followup::getFollowupDate)
                .findFirst()
                .orElse(null);

        return new LeadResponse(
                lead.getId(),
                lead.getClient() != null ? lead.getClient().getId() : null,
                lead.getClient() != null ? lead.getClient().getCompanyName() : null,
                lead.getLeadName(),
                lead.getContactPerson(),
                lead.getPhone(),
                lead.getEmail(),
                lead.getLeadSource(),
                lead.getProductService(),
                lead.getStatus(),
                lead.getAssignedUser() != null ? lead.getAssignedUser().getId() : null,
                lead.getAssignedUser() != null ? lead.getAssignedUser().getFullName() : null,
                lead.getRemarks(),
                nextFollowup,
                lead.getCreatedAt(),
                lead.getUpdatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
