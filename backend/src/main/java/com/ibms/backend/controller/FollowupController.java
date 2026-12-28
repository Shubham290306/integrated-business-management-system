package com.ibms.backend.controller;

import com.ibms.backend.dto.FollowupCompleteRequest;
import com.ibms.backend.dto.FollowupRequest;
import com.ibms.backend.dto.FollowupResponse;
import com.ibms.backend.service.FollowupService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/followups")
public class FollowupController {

    private final FollowupService followupService;

    public FollowupController(FollowupService followupService) {
        this.followupService = followupService;
    }

    @GetMapping
    public List<FollowupResponse> listFollowups(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long leadId) {
        return followupService.listFollowups(category, leadId);
    }

    @PostMapping
    public ResponseEntity<FollowupResponse> scheduleFollowup(@Valid @RequestBody FollowupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(followupService.scheduleFollowup(request));
    }

    @PatchMapping("/{id}/complete")
    public FollowupResponse completeFollowup(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) FollowupCompleteRequest request) {
        return followupService.completeFollowup(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFollowup(@PathVariable Long id) {
        followupService.deleteFollowup(id);
        return ResponseEntity.noContent().build();
    }
}
