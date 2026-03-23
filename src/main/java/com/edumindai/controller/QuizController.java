package com.edumindai.controller;

import com.edumindai.dto.QuizSubmissionDto;
import com.edumindai.model.Quiz;
import com.edumindai.service.DocumentService;
import com.edumindai.service.QuizService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/quiz")
public class QuizController {

private final QuizService quizService;
    private final DocumentService documentService;

    public QuizController(QuizService quizService, DocumentService documentService) {
        this.quizService = quizService;
        this.documentService = documentService;
    }

    // =========================
    // GENERATE QUIZ
    // =========================
    @GetMapping("/{documentId}")
    public String generateOrGetQuiz(@PathVariable Long documentId, Principal principal, Model model) throws JsonProcessingException {

        // Validate document exists first
        documentService.getDocumentById(documentId);

        // Generate quiz
        Quiz quiz = quizService.generateQuiz(documentId, 
                (principal != null) ? principal.getName() : "demo-user");

        // Directly pass raw JSON (no DTO parsing)
        String quizJson = quiz.getQuizJson();

        model.addAttribute("quiz", quiz);
        model.addAttribute("quizJson", quizJson);

        return "quiz";
    }

    // =========================
    // SUBMIT QUIZ
    // =========================
@PostMapping("/submit")
    public String submitQuiz(@ModelAttribute QuizSubmissionDto dto) {

        Quiz updatedQuiz = quizService.submitQuiz(dto);

        return "redirect:/quiz/result/" + updatedQuiz.getId();
    }

    // =========================
    // RESULT PAGE
    // =========================
    @GetMapping("/result/{quizId}")
    public String quizResult(@PathVariable Long quizId, Model model) {

        Quiz quiz = quizService.getQuizById(quizId);

        model.addAttribute("quiz", quiz);

        return "quiz-result";
    }
}