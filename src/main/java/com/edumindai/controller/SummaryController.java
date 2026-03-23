package com.edumindai.controller;

import com.edumindai.model.Document;
import com.edumindai.model.Summary;
import com.edumindai.service.DocumentService;
import com.edumindai.service.SummaryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/summary")
public class SummaryController {

    private final SummaryService summaryService;
    private final DocumentService documentService;

    public SummaryController(SummaryService summaryService,
                             DocumentService documentService) {
        this.summaryService = summaryService;
        this.documentService = documentService;
    }

    // =========================
    // GENERATE SUMMARY
    // =========================
    @GetMapping("/{documentId}")
    public String getSummary(@PathVariable Long documentId,
                            Principal principal,
                            Model model) {

        try {
            String username = (principal != null) ? principal.getName() : "demo-user";

            // ✅ Fetch document safely
            Document document = documentService.getDocumentById(documentId);

            if (document == null || document.getContent() == null || document.getContent().isBlank()) {
                model.addAttribute("error", "Document content is empty or not found.");
                return "summary";
            }

            // ✅ Generate summary
            Summary summary = summaryService.generateSummary(documentId, username);

            // ✅ Add data to UI
            model.addAttribute("summary", summary);
            model.addAttribute("document", document);
            model.addAttribute("username", username);

        } catch (Exception e) {
            e.printStackTrace(); // 🔥 IMPORTANT for debugging

            model.addAttribute("error", "Something went wrong: " + e.getMessage());
        }

        return "summary";
    }
}