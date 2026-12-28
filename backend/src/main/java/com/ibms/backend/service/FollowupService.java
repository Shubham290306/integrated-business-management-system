package com.ibms.backend.service;

import com.ibms.backend.dto.FollowupCompleteRequest;
import com.ibms.backend.dto.FollowupRequest;
import com.ibms.backend.dto.FollowupResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Followup;
import com.ibms.backend.model.Lead;
import com.ibms.backend.model.User;
import com.ibms.backend.model.enums.FollowupStatus;
import com.ibms.backend.model.enums.LeadStatus;
import com.ibms.backend.repository.FollowupRepository;
import com.ibms.backend.repository.LeadRepository;
import com.ibms.backend.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowupService {

    private final FollowupRepository followupRepository;
    private final LeadRepository leadRepository;
    private final UserRepository userRepository;

    public FollowupService(
            FollowupRepository followupRepository,
            LeadRepository leadRepository,
            UserRepository userRepository) {
        this.followupRepository = followupRepository;
        this.leadRepository = leadRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<FollowupResponse> listFollowups(String category, Long leadId) {
        List<Followup> source = leadId != null
                ? followupRepository.findByLeadIdOrderByFollowupDateDescIdDesc(leadId)
                : followupRepository.findAllByOrderByFollowupDateAsc();

        String normalizedCategory = category == null ? "" : category.trim().toUpperCase();
        return source.stream()
                .map(this::toResponse)
                .filter(item -> normalizedCategory.isEmpty() || item.category().equals(normalizedCategory))
                .toList();
    }

    @Transactional
    public FollowupResponse scheduleFollowup(FollowupRequest request) {
        Lead lead = leadRepository.findById(request.leadId())
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + request.leadId()));

        User executive = null;
        if (request.assignedUserId() != null) {
            executive = userRepository.findById(request.assignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Executive user not found with id: " + request.assignedUserId()));
        } else if (lead.getAssignedUser() != null) {
            executive = lead.getAssignedUser();
        }

        Followup followup = new Followup();
        followup.setLead(lead);
        followup.setAssignedUser(executive);
        followup.setFollowupDate(request.followupDate());
        followup.setNextFollowupDate(request.nextFollowupDate());
        followup.setStatus(FollowupStatus.SCHEDULED);
        followup.setRemarks(trimToNull(request.remarks()));

        // Move a NEW lead to IN_PROGRESS automatically when follow-up activity starts.
        if (lead.getStatus() == LeadStatus.NEW) {
            lead.setStatus(LeadStatus.IN_PROGRESS);
            leadRepository.save(lead);
        }

        return toResponse(followupRepository.save(followup));
    }

    @Transactional
    public FollowupResponse completeFollowup(Long id, FollowupCompleteRequest request) {
        Followup followup = followupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Follow-up not found with id: " + id));

        if (followup.getStatus() == FollowupStatus.COMPLETED) {
            throw new BadRequestException("Follow-up is already completed.");
        }

        followup.setStatus(FollowupStatus.COMPLETED);
        if (request != null) {
            if (request.remarks() != null && !request.remarks().trim().isEmpty()) {
                followup.setRemarks(request.remarks().trim());
            }
            followup.setNextFollowupDate(request.nextFollowupDate());
        }
        Followup saved = followupRepository.save(followup);

        // Preserve history: create a new SCHEDULED follow-up if nextFollowupDate is set.
        if (request != null && request.nextFollowupDate() != null) {
            Followup next = new Followup();
            next.setLead(followup.getLead());
            next.setAssignedUser(followup.getAssignedUser());
            next.setFollowupDate(request.nextFollowupDate());
            next.setStatus(FollowupStatus.SCHEDULED);
            next.setRemarks("Next follow-up scheduled");
            followupRepository.save(next);
        }

        return toResponse(saved);
    }

    @Transactional
    public void deleteFollowup(Long id) {
        Followup followup = followupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Follow-up not found with id: " + id));
        followupRepository.delete(followup);
    }

    public FollowupResponse toResponse(Followup followup) {
        return new FollowupResponse(
                followup.getId(),
                followup.getLead().getId(),
                followup.getLead().getLeadName(),
                followup.getAssignedUser() != null ? followup.getAssignedUser().getId() : null,
                followup.getAssignedUser() != null ? followup.getAssignedUser().getFullName() : null,
                followup.getFollowupDate(),
                followup.getNextFollowupDate(),
                followup.getStatus(),
                deriveCategory(followup),
                followup.getRemarks(),
                followup.getCreatedAt()
        );
    }

    private String deriveCategory(Followup followup) {
        if (followup.getStatus() == FollowupStatus.COMPLETED) {
            return "COMPLETED";
        }
        return followup.getFollowupDate().isBefore(LocalDate.now()) ? "PENDING" : "UPCOMING";
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
