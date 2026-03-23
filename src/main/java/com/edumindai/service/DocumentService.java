package com.edumindai.service;

import com.edumindai.exception.InvalidFileFormatException;
import com.edumindai.exception.ResourceNotFoundException;
import com.edumindai.model.Document;
import com.edumindai.model.User;
import com.edumindai.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserService userService;
    private final FileProcessingService fileProcessingService;

    // Maximum file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public DocumentService(DocumentRepository documentRepository, UserService userService, 
                          FileProcessingService fileProcessingService) {
        this.documentRepository = documentRepository;
        this.userService = userService;
        this.fileProcessingService = fileProcessingService;
    }

    @Transactional
    public Document uploadDocument(MultipartFile file, String username) {
        if (file.isEmpty()) {
            throw new InvalidFileFormatException("File is empty.");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new InvalidFileFormatException("File name is null.");
        }

        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileFormatException("File size exceeds maximum limit of 10MB.");
        }

        // Validate file type
        String extension = fileName.toLowerCase();
        boolean isValidType = extension.endsWith(".pdf") || 
                             extension.endsWith(".pptx") || 
                             extension.endsWith(".ppt") ||
                             extension.endsWith(".jpg") || 
                             extension.endsWith(".jpeg") ||
                             extension.endsWith(".png") ||
                             extension.endsWith(".gif") ||
                             extension.endsWith(".txt");
        
        if (!isValidType) {
            throw new InvalidFileFormatException("Unsupported file format. Allowed: PDF, PPTX, Images (JPG, PNG, GIF), TXT.");
        }

        try {
            // Extract text based on file type
            String content = fileProcessingService.extractText(file);
            
            if (content == null || content.trim().isEmpty()) {
                throw new InvalidFileFormatException("No text content could be extracted from the file.");
            }

            User user = userService.findByUsername(username);

            Document document = new Document();
            document.setUser(user);
            document.setFileName(fileName);
            document.setFileType(fileProcessingService.getFileType(fileName));
            document.setContent(content);

            return documentRepository.save(document);

        } catch (IOException e) {
            throw new RuntimeException("Failed to process file: " + e.getMessage(), e);
        }
    }

    public List<Document> getUserDocuments(String username) {
        User user = userService.findByUsername(username);
        return documentRepository.findByUserIdOrderByUploadedAtDesc(user.getId());
    }

    public Document getDocumentById(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));
    }
}
