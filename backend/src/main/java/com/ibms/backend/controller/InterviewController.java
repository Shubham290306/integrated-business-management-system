package com.ibms.backend.controller;

import com.ibms.backend.dto.InterviewRequest;
import com.ibms.backend.dto.InterviewResponse;
import com.ibms.backend.dto.InterviewResultRequest;
import com.ibms.backend.model.enums.InterviewResult;
import com.ibms.backend.service.InterviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping
    public List<InterviewResponse> listInterviews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) InterviewResult result,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) Long candidateId) {
        return interviewService.getInterviews(keyword, result, jobId, candidateId);
    }

    @GetMapping("/{id}")
    public InterviewResponse getInterview(@PathVariable Long id) {
        return interviewService.getInterviewById(id);
    }

    @PostMapping
    public ResponseEntity<InterviewResponse> scheduleInterview(@Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.scheduleInterview(request));
    }

    @PatchMapping("/{id}/result")
    public InterviewResponse updateInterviewResult(
            @PathVariable Long id,
            @Valid @RequestBody InterviewResultRequest request) {
        return interviewService.updateInterviewResult(id, request);
    }
}
