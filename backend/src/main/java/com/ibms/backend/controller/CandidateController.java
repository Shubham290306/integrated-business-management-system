package com.ibms.backend.controller;

import com.ibms.backend.dto.CandidateDetailResponse;
import com.ibms.backend.dto.CandidateRequest;
import com.ibms.backend.dto.CandidateResponse;
import com.ibms.backend.dto.ResumeResponse;
import com.ibms.backend.service.CandidateService;
import com.ibms.backend.service.ResumeStorageService.LoadedResume;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public List<CandidateResponse> searchCandidates(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String qualification,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) BigDecimal minExperience,
            @RequestParam(required = false) BigDecimal maxExperience) {
        return candidateService.searchCandidates(
                keyword, qualification, skill, minExperience, maxExperience);
    }

    @GetMapping("/{id}")
    public CandidateDetailResponse getCandidate(@PathVariable Long id) {
        return candidateService.getCandidateDetail(id);
    }

    @PostMapping
    public ResponseEntity<CandidateResponse> createCandidate(@Valid @RequestBody CandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidateService.createCandidate(request));
    }

    @PutMapping("/{id}")
    public CandidateResponse updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateRequest request) {
        return candidateService.updateCandidate(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<ResumeResponse> uploadResume(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidateService.uploadResume(id, file));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean inline) {
        LoadedResume resume = candidateService.loadResume(id);

        HttpHeaders headers = new HttpHeaders();
        ContentDisposition.Builder disposition = inline
                ? ContentDisposition.inline()
                : ContentDisposition.attachment();
        headers.setContentDisposition(disposition
                .filename(resume.fileName(), StandardCharsets.UTF_8)
                .build());
        headers.setContentType(mediaTypeFor(resume.fileType()));

        return ResponseEntity.ok()
                .headers(headers)
                .body(resume.resource());
    }

    private MediaType mediaTypeFor(String fileType) {
        return switch (fileType == null ? "" : fileType.toLowerCase()) {
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "doc" -> MediaType.parseMediaType("application/msword");
            case "docx" -> MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
}
