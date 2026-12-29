package com.ibms.backend.service;

import com.ibms.backend.dto.FinanceDocumentResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Document;
import com.ibms.backend.model.enums.DocumentType;
import com.ibms.backend.model.enums.VerificationStatus;
import com.ibms.backend.repository.DocumentRepository;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Handles secure upload, storage, listing, download, and file-presence status
 * for credit card and loan application documents.
 * Note: verification_status only records whether staff checked the file is present
 * and readable; it is NOT a KYC or credit approval.
 */
@Service
public class FinanceDocumentService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "jpg", "jpeg", "png");

    private final Path uploadRoot;
    private final DocumentRepository documentRepository;

    public FinanceDocumentService(
            @Value("${app.finance.upload.dir:uploads/finance}") String uploadDir,
            DocumentRepository documentRepository) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.documentRepository = documentRepository;
    }

    public List<FinanceDocumentResponse> listForCreditCard(Long creditCardId) {
        return documentRepository.findByCreditCardApplicationIdOrderByUploadedAtDesc(creditCardId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FinanceDocumentResponse> listForLoan(Long loanId) {
        return documentRepository.findByLoanApplicationIdOrderByUploadedAtDesc(loanId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FinanceDocumentResponse storeForCreditCard(Long creditCardId, DocumentType documentType, MultipartFile file) {
        return storeDocument(creditCardId, null, documentType, file);
    }

    @Transactional
    public FinanceDocumentResponse storeForLoan(Long loanId, DocumentType documentType, MultipartFile file) {
        return storeDocument(null, loanId, documentType, file);
    }

    @Transactional
    public FinanceDocumentResponse updateVerificationStatus(Long documentId, VerificationStatus status) {
        Document doc = findFinanceDocumentOrThrow(documentId);
        doc.setVerificationStatus(status);
        return toResponse(documentRepository.save(doc));
    }

    public Resource loadAsResource(Long documentId) {
        Document doc = findFinanceDocumentOrThrow(documentId);
        try {
            Path filePath = Paths.get(doc.getStoragePath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Document file not found on server.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Document file not found on server.");
        }
    }

    public Document getDocumentMetadata(Long documentId) {
        return findFinanceDocumentOrThrow(documentId);
    }

    @Transactional
    public void deleteDocument(Long documentId) {
        Document doc = findFinanceDocumentOrThrow(documentId);
        deleteFileQuietly(doc.getStoragePath());
        documentRepository.delete(doc);
    }

    @Transactional
    public void deleteAllForCreditCard(Long creditCardId) {
        List<Document> docs = documentRepository.findByCreditCardApplicationIdOrderByUploadedAtDesc(creditCardId);
        for (Document doc : docs) {
            deleteFileQuietly(doc.getStoragePath());
        }
        documentRepository.deleteAll(docs);
    }

    @Transactional
    public void deleteAllForLoan(Long loanId) {
        List<Document> docs = documentRepository.findByLoanApplicationIdOrderByUploadedAtDesc(loanId);
        for (Document doc : docs) {
            deleteFileQuietly(doc.getStoragePath());
        }
        documentRepository.deleteAll(docs);
    }

    private FinanceDocumentResponse storeDocument(
            Long creditCardId,
            Long loanId,
            DocumentType documentType,
            MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a document file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Document file must be 5 MB or smaller.");
        }

        DocumentType effectiveType = documentType != null ? documentType : DocumentType.OTHER;
        if (effectiveType == DocumentType.RESUME) {
            throw new BadRequestException("RESUME document type is only for recruitment candidates.");
        }

        String originalName = Path.of(file.getOriginalFilename() == null ? "document" : file.getOriginalFilename())
                .getFileName()
                .toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Invalid file type. Only PDF, DOC, DOCX, JPG, JPEG, and PNG files are allowed.");
        }

        try {
            Files.createDirectories(uploadRoot);
            String prefix = creditCardId != null ? "cc_" + creditCardId : "loan_" + loanId;
            String storedFileName = prefix + "_" + UUID.randomUUID() + "_" + originalName;
            Path targetPath = uploadRoot.resolve(storedFileName).normalize();

            if (!targetPath.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid file path.");
            }

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            Document doc = new Document();
            doc.setFileName(originalName);
            doc.setFileType(extension);
            doc.setDocumentType(effectiveType);
            doc.setStoragePath(targetPath.toString());
            doc.setCreditCardApplicationId(creditCardId);
            doc.setLoanApplicationId(loanId);
            doc.setVerificationStatus(VerificationStatus.RECEIVED);

            return toResponse(documentRepository.save(doc));
        } catch (IOException ex) {
            throw new BadRequestException("Could not store uploaded document.");
        }
    }

    private Document findFinanceDocumentOrThrow(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + documentId));
        if (doc.getCreditCardApplicationId() == null && doc.getLoanApplicationId() == null) {
            throw new BadRequestException("Document is not linked to a financial application.");
        }
        return doc;
    }

    private void deleteFileQuietly(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(storagePath));
        } catch (IOException ignored) {
            // Keep metadata deletion reliable even if a dummy seeded file does not exist on disk
        }
    }

    private String extractExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDot + 1).toLowerCase();
    }

    private FinanceDocumentResponse toResponse(Document doc) {
        return new FinanceDocumentResponse(
                doc.getId(),
                doc.getFileName(),
                doc.getFileType(),
                doc.getDocumentType(),
                doc.getVerificationStatus(),
                doc.getCreditCardApplicationId(),
                doc.getLoanApplicationId(),
                doc.getUploadedAt());
    }
}
