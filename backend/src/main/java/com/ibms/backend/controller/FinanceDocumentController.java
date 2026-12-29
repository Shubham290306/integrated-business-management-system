package com.ibms.backend.controller;

import com.ibms.backend.dto.DocumentVerificationRequest;
import com.ibms.backend.dto.FinanceDocumentResponse;
import com.ibms.backend.model.Document;
import com.ibms.backend.service.FinanceDocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/documents")
public class FinanceDocumentController {

    private final FinanceDocumentService documentService;

    public FinanceDocumentController(FinanceDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/{docId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long docId) {
        Document meta = documentService.getDocumentMetadata(docId);
        Resource resource = documentService.loadAsResource(docId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getFileName() + "\"")
                .body(resource);
    }

    @PatchMapping("/{docId}/verification")
    public FinanceDocumentResponse updateVerification(
            @PathVariable Long docId,
            @Valid @RequestBody DocumentVerificationRequest request) {
        return documentService.updateVerificationStatus(docId, request.verificationStatus());
    }

    @DeleteMapping("/{docId}")
    public ResponseEntity<Void> delete(@PathVariable Long docId) {
        documentService.deleteDocument(docId);
        return ResponseEntity.noContent().build();
    }
}
