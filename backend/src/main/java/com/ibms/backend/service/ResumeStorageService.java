package com.ibms.backend.service;

import com.ibms.backend.dto.ResumeResponse;
import com.ibms.backend.exception.BadRequestException;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Candidate;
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
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Handles secure validation, disk storage, and retrieval of candidate resume files.
 */
@Service
public class ResumeStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "jpg", "jpeg");

    private final Path uploadRoot;
    private final DocumentRepository documentRepository;

    public ResumeStorageService(
            @Value("${app.upload.dir:uploads/resumes}") String uploadDir,
            DocumentRepository documentRepository) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.documentRepository = documentRepository;
    }

    @Transactional
    public ResumeResponse storeResume(Candidate candidate, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a resume file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Resume file must be 5 MB or smaller.");
        }

        String originalName = Path.of(file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename())
                .getFileName()
                .toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Invalid resume file type. Only PDF, DOC, DOCX, JPG, and JPEG files are allowed.");
        }

        try {
            Files.createDirectories(uploadRoot);
            String storedFileName = "candidate_" + candidate.getId() + "_" + UUID.randomUUID() + "_" + originalName;
            Path targetPath = uploadRoot.resolve(storedFileName).normalize();

            // Guard against path traversal outside the upload directory
            if (!targetPath.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid file path.");
            }

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // Replace existing resume metadata if candidate already had one
            Document doc = documentRepository
                    .findFirstByCandidateIdAndDocumentTypeOrderByUploadedAtDesc(candidate.getId(), DocumentType.RESUME)
                    .orElseGet(Document::new);

            deleteOldFileIfExists(doc.getStoragePath());

            doc.setFileName(originalName);
            doc.setFileType(extension);
            doc.setDocumentType(DocumentType.RESUME);
            doc.setStoragePath(Paths.get("uploads", "resumes", storedFileName).toString().replace("\\", "/"));
            doc.setCandidate(candidate);
            doc.setCreditCardApplicationId(null);
            doc.setLoanApplicationId(null);
            doc.setVerificationStatus(VerificationStatus.RECEIVED);

            Document saved = documentRepository.save(doc);
            return ResumeResponse.from(saved, candidate.getId());
        } catch (IOException ex) {
            throw new BadRequestException("Could not save resume file. Please try again.");
        }
    }

    @Transactional(readOnly = true)
    public ResumeResponse getLatestResumeMetadata(Long candidateId) {
        return documentRepository
                .findFirstByCandidateIdAndDocumentTypeOrderByUploadedAtDesc(candidateId, DocumentType.RESUME)
                .map(doc -> ResumeResponse.from(doc, candidateId))
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public LoadedResume loadResumeFile(Long candidateId) {
        Document doc = documentRepository
                .findFirstByCandidateIdAndDocumentTypeOrderByUploadedAtDesc(candidateId, DocumentType.RESUME)
                .orElseThrow(() -> new ResourceNotFoundException("No resume uploaded for candidate id: " + candidateId));

        Path fileNameOnly = Paths.get(doc.getStoragePath()).getFileName();
        Path resolved = uploadRoot.resolve(fileNameOnly).normalize();
        if (!resolved.startsWith(uploadRoot) || !Files.exists(resolved)) {
            throw new ResourceNotFoundException(
                    "Resume file is not present on server yet. Please upload a test resume file for this candidate.");
        }

        try {
            Resource resource = new UrlResource(resolved.toUri());
            return new LoadedResume(resource, doc.getFileName(), doc.getFileType());
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Unable to read resume file.");
        }
    }

    @Transactional
    public void deleteCandidateResumes(Long candidateId) {
        for (Document doc : documentRepository.findByCandidateIdAndDocumentType(candidateId, DocumentType.RESUME)) {
            deleteOldFileIfExists(doc.getStoragePath());
            documentRepository.delete(doc);
        }
    }

    private void deleteOldFileIfExists(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Path fileNameOnly = Paths.get(storagePath).getFileName();
            if (fileNameOnly != null) {
                Path oldPath = uploadRoot.resolve(fileNameOnly).normalize();
                if (oldPath.startsWith(uploadRoot)) {
                    Files.deleteIfExists(oldPath);
                }
            }
        } catch (IOException ignored) {
            // Do not fail update if an old dummy file path was not on disk
        }
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase();
    }

    public record LoadedResume(Resource resource, String fileName, String fileType) {
    }
}
