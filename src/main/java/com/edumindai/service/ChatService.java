package com.edumindai.service;

import com.edumindai.model.ChatHistory;
import com.edumindai.model.Document;
import com.edumindai.model.User;
import com.edumindai.repository.ChatHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final ChatHistoryRepository chatHistoryRepository;
    private final DocumentService documentService;
    private final UserService userService;
    private final AIService aiService;

    public ChatService(ChatHistoryRepository chatHistoryRepository,
                       DocumentService documentService,
                       UserService userService,
                       AIService aiService) {
        this.chatHistoryRepository = chatHistoryRepository;
        this.documentService = documentService;
        this.userService = userService;
        this.aiService = aiService;
    }

    // =========================
    // MAIN CHAT METHOD (UPDATED)
    // =========================
    @Transactional
    public ChatHistory askQuestion(Long documentId,
                                   String question,
                                   String username,
                                   String modelType) {

        Document document = documentService.getDocumentById(documentId);
        User user = userService.findByUsername(username);

        if (question == null || question.trim().isEmpty()) {
            question = "Explain simply";
        }

        String content = document.getContent();
        if (content == null) content = "";

        if (content.length() > 3000) {
            content = content.substring(0, 3000);
        }

        String answer;

        try {
            // 🔥 USE SELECTED MODEL
            if ("nvidia".equalsIgnoreCase(modelType)) {
                answer = aiService.answerQuestionWithModel(content, question, "nvidia");
            } else {
                answer = aiService.answerQuestionWithModel(content, question, "gemini");
            }

        } catch (Exception e) {
            answer = "⚠️ AI failed. Try again.";
        }

        ChatHistory chat = new ChatHistory();
        chat.setUser(user);
        chat.setDocument(document);
        chat.setQuestion(question);
        chat.setAnswer(answer);
        chat.setCreatedAt(LocalDateTime.now());

        return chatHistoryRepository.save(chat);
    }

    // =========================
    // HISTORY
    // =========================
    public List<ChatHistory> getChatHistoryByDocument(Long documentId) {
        return chatHistoryRepository.findByDocumentIdOrderByCreatedAtAsc(documentId);
    }
}