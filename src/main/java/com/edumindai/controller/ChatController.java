package com.edumindai.controller;

import com.edumindai.model.ChatHistory;
import com.edumindai.model.Document;
import com.edumindai.service.ChatService;
import com.edumindai.service.DocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final DocumentService documentService;

    public ChatController(ChatService chatService, DocumentService documentService) {
        this.chatService = chatService;
        this.documentService = documentService;
    }

    // =========================
    // CHAT PAGE
    // =========================
    @GetMapping("/{documentId}")
    public String chatPage(@PathVariable Long documentId, Model model) {

        Document document = documentService.getDocumentById(documentId);
        List<ChatHistory> history = chatService.getChatHistoryByDocument(documentId);

        model.addAttribute("document", document);
        model.addAttribute("history", history);

        return "chat";
    }

    // =========================
    // ASK QUESTION (WITH MODEL SUPPORT)
    // =========================
    @PostMapping("/{documentId}/ask")
    public String askQuestion(
            @PathVariable Long documentId,
            @RequestParam("question") String question,
            @RequestParam(value = "model", defaultValue = "gemini") String modelType,
            Principal principal) {

        if (question == null || question.isBlank()) {
            return "redirect:/chat/" + documentId;
        }

        chatService.askQuestion(documentId, question, principal.getName(), modelType);

        return "redirect:/chat/" + documentId + "?model=" + modelType;
    }
}