package com.ibms.backend.controller;

import com.ibms.backend.dto.CreditCardApplicationRequest;
import com.ibms.backend.dto.CreditCardApplicationResponse;
import com.ibms.backend.dto.CreditCardStatusRequest;
import com.ibms.backend.dto.FinanceDocumentResponse;
import com.ibms.backend.model.enums.CreditCardStatus;
import com.ibms.backend.model.enums.DocumentType;
import com.ibms.backend.service.CreditCardApplicationService;
import com.ibms.backend.service.FinanceDocumentService;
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
@RequestMapping("/api/credit-cards")
public class CreditCardApplicationController {

    private final CreditCardApplicationService service;
    private final FinanceDocumentService documentService;

    public CreditCardApplicationController(
            CreditCardApplicationService service,
            FinanceDocumentService documentService) {
        this.service = service;
        this.documentService = documentService;
    }

    @GetMapping
    public List<CreditCardApplicationResponse> list(
            @RequestParam(required = false) CreditCardStatus status,
            @RequestParam(required = false) String keyword) {
        return service.list(status, keyword);
    }

    @GetMapping("/{id}")
    public CreditCardApplicationResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<CreditCardApplicationResponse> create(
            @Valid @RequestBody CreditCardApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public CreditCardApplicationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreditCardApplicationRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public CreditCardApplicationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody CreditCardStatusRequest request) {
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
        return documentService.listForCreditCard(id);
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FinanceDocumentResponse> uploadDocument(
            @PathVariable Long id,
            @RequestParam(defaultValue = "OTHER") DocumentType documentType,
            @RequestParam("file") MultipartFile file) {
        service.findOrThrow(id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.storeForCreditCard(id, documentType, file));
    }
}
