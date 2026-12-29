package com.ibms.backend.controller;

import com.ibms.backend.dto.FinanceDocumentResponse;
import com.ibms.backend.dto.LoanApplicationRequest;
import com.ibms.backend.dto.LoanApplicationResponse;
import com.ibms.backend.dto.LoanStatusRequest;
import com.ibms.backend.model.enums.DocumentType;
import com.ibms.backend.model.enums.LoanStatus;
import com.ibms.backend.model.enums.LoanType;
import com.ibms.backend.service.FinanceDocumentService;
import com.ibms.backend.service.LoanApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/loans")
public class LoanApplicationController {

    private final LoanApplicationService service;
    private final FinanceDocumentService documentService;

    public LoanApplicationController(
            LoanApplicationService service,
            FinanceDocumentService documentService) {
        this.service = service;
        this.documentService = documentService;
    }

    @GetMapping
    public List<LoanApplicationResponse> list(
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) LoanType loanType,
            @RequestParam(required = false) String keyword) {
        return service.list(status, loanType, keyword);
    }

    @GetMapping("/{id}")
    public LoanApplicationResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<LoanApplicationResponse> create(
            @Valid @RequestBody LoanApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public LoanApplicationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody LoanApplicationRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public LoanApplicationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody LoanStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/documents")
    public List<FinanceDocumentResponse> listDocuments(@PathVariable Long id) {
        service.findOrThrow(id);
        return documentService.listForLoan(id);
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FinanceDocumentResponse> uploadDocument(
            @PathVariable Long id,
            @RequestParam(defaultValue = "OTHER") DocumentType documentType,
            @RequestParam("file") MultipartFile file) {
        service.findOrThrow(id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.storeForLoan(id, documentType, file));
    }
}
