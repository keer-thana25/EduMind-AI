package com.edumindai.service;

import com.edumindai.dto.QuizSubmissionDto;
import com.edumindai.exception.ResourceNotFoundException;
import com.edumindai.model.Document;
import com.edumindai.model.Quiz;
import com.edumindai.model.User;
import com.edumindai.repository.QuizRepository;
import com.edumindai.service.AIService;
import com.edumindai.service.DocumentService;
import com.edumindai.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final DocumentService documentService;
    private final UserService userService;
    private final AIService aiService;
    private final ObjectMapper objectMapper;

    public QuizService(QuizRepository quizRepository,
                       DocumentService documentService,
                       UserService userService,
                       AIService aiService,
                       ObjectMapper objectMapper) {
        this.quizRepository = quizRepository;
        this.documentService = documentService;
        this.userService = userService;
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public Quiz generateQuiz(Long documentId, String username) {
        // 1. Check existing quiz
        Quiz existingQuiz = quizRepository.findByDocumentId(documentId).orElse(null);
        if (existingQuiz != null) {
            return existingQuiz;
        }

        // 2. Validate document exists (throws ResourceNotFoundException if missing)
        Document document = documentService.getDocumentById(documentId);

        // 3. Validate user exists
        User user = userService.findByUsername(username);

        // 4. Generate quiz content from document
        String content = document.getContent() != null ? document.getContent() : "";
        if (content.length() > 3000) {
            content = content.substring(0, 3000);
        }

        String quizJson;
        try {
            quizJson = aiService.generateQuiz(content);
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback with index for scoring
            quizJson = """
                [
                  {
                    "question": "Document-based question: What is the main topic?",
                    "options": ["Topic A", "Topic B", "Topic C", "Topic D"],
                    "correctAnswer": "Topic A",
                    "index": 0
                  }
                ]
                """;
        }

        // 5. Create quiz with ALL required fields set (no nulls)
        Quiz quiz = Quiz.builder()
                .user(user)
                .document(document)
                .quizJson(quizJson)
                .score(0)
                .feedback("Quiz generated from document ID: " + documentId)
                .build();

        // 6. Save and return
        return quizRepository.save(quiz);
    }

    // Submit quiz scoring (unchanged logic)
    public Quiz submitQuiz(QuizSubmissionDto dto) {
        Quiz quiz = quizRepository.findById(dto.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found: " + dto.getQuizId()));

        try {
            JsonNode quizArray = objectMapper.readTree(quiz.getQuizJson());
            int totalQuestions = quizArray.size();
            int correctAnswers = 0;

            for (JsonNode q : quizArray) {
                int qIndex = q.get("index").asInt(-1);
                if (qIndex >= 0) {
                    String correct = q.get("correctAnswer").asText();
                    String userAnswer = dto.getAnswers().get(qIndex);
                    if (userAnswer != null && userAnswer.equalsIgnoreCase(correct)) {
                        correctAnswers++;
                    }
                }
            }

            double scorePercent = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0;
            quiz.setScore((int) scorePercent);
            quiz.setFeedback(String.format("Score: %d/%d (%.1f%%)", correctAnswers, totalQuestions, scorePercent));

            return quizRepository.save(quiz);
        } catch (Exception e) {
            throw new RuntimeException("Scoring failed: " + e.getMessage(), e);
        }
    }

    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found: " + id));
    }
}
