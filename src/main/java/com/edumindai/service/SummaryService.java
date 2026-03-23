package com.edumindai.service;

import com.edumindai.model.Document;
import com.edumindai.model.Summary;
import com.edumindai.repository.SummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SummaryService {

    private final SummaryRepository summaryRepository;
    private final DocumentService documentService;
    private final AIService aiService;

    public SummaryService(SummaryRepository summaryRepository,
                          DocumentService documentService,
                          AIService aiService) {
        this.summaryRepository = summaryRepository;
        this.documentService = documentService;
        this.aiService = aiService;
    }

    // =========================
    // GENERATE SUMMARY
    // =========================
    @Transactional
    public Summary generateSummary(Long documentId, String username) {

        Document document = documentService.getDocumentById(documentId);

        return summaryRepository.findByDocumentId(documentId)
                .orElseGet(() -> {

                    String content = document.getContent();

                    if (content == null) content = "";
                    if (content.length() > 3000) {
                        content = content.substring(0, 3000);
                    }

                    String summaryContent;

                    try {
                        summaryContent = aiService.generateSummary(content);
                    } catch (Exception e) {
                        e.printStackTrace();
                        summaryContent = "AI failed. Try again.";
                    }

                    Summary summary = new Summary();
                    summary.setUser(document.getUser());
                    summary.setDocument(document);
                    summary.setSummaryContent(summaryContent);

                    return summaryRepository.save(summary);
                });
    }

    // =========================
    // GET USER SUMMARIES
    // =========================
    public List<Summary> getUserSummaries(Long userId) {
        return summaryRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // =========================
    // GET SUMMARY BY ID
    // =========================
    public Summary getSummaryById(Long id) {
        return summaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Summary not found"));
    }
}