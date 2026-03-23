package com.edumindai.controller;

import com.edumindai.model.Document;
import com.edumindai.service.DocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/document")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/upload")
    public String uploadPage() {
        return "upload";
    }

    @PostMapping("/upload")
    public String uploadDocument(@RequestParam("file") MultipartFile file,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        
        Document document = documentService.uploadDocument(file, principal.getName());
        redirectAttributes.addFlashAttribute("message", "File uploaded successfully!");
        return "redirect:/document/view/" + document.getId();
    }

    @GetMapping("/view/{id}")
    public String viewDocument(@PathVariable Long id, Model model) {
        Document document = documentService.getDocumentById(id);
        model.addAttribute("document", document);
        return "document-view";
    }
}
