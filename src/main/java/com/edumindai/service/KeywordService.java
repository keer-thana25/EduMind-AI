package com.edumindai.service;

import com.edumindai.model.Document;
import com.edumindai.model.Keyword;
import com.edumindai.repository.KeywordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class KeywordService {

    private final KeywordRepository keywordRepository;
    private final DocumentService documentService;
    private final AIService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public KeywordService(KeywordRepository keywordRepository,
                          DocumentService documentService,
                          AIService aiService) {
        this.keywordRepository = keywordRepository;
        this.documentService = documentService;
        this.aiService = aiService;
    }

    // =========================
    // EXTRACT + SAVE KEYWORDS
    // =========================
    @Transactional
    public List<Keyword> extractAndSaveKeywords(Long documentId) {

        Document document = documentService.getDocumentById(documentId);

        // If already exists → return
        List<Keyword> existingKeywords = keywordRepository.findByDocumentId(documentId);
        if (!existingKeywords.isEmpty()) {
            return existingKeywords;
        }

        String keywordsString = aiService.extractKeywords(document.getContent());

        List<Keyword> savedKeywords = new ArrayList<>();

        try {
            // Try strict JSON parsing first
            String[] words = objectMapper.readValue(keywordsString, String[].class);

            for (String word : words) {
                addKeyword(savedKeywords, document, word);
            }

        } catch (Exception e) {

            // Fallback parsing if AI returns messy text
            String cleaned = keywordsString
                    .replace("[", "")
                    .replace("]", "")
                    .replace("\"", "");

            String[] words = cleaned.split(",");

            for (String word : words) {
                addKeyword(savedKeywords, document, word);
            }
        }

        return keywordRepository.saveAll(savedKeywords);
    }

    // =========================
    // SAFE ADD KEYWORD
    // =========================
    private void addKeyword(List<Keyword> list, Document document, String word) {

        if (word == null) return;

        String cleanWord = word.trim();

        if (cleanWord.isEmpty()) return;

        Keyword keyword = new Keyword();
        keyword.setUser(document.getUser());
        keyword.setDocument(document);
        keyword.setWord(cleanWord);

        list.add(keyword);
    }

    // =========================
    // GET KEYWORDS
    // =========================
    public List<Keyword> getKeywordsByDocument(Long documentId) {
        return keywordRepository.findByDocumentId(documentId);
    }
}