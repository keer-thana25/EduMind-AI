package com.edumindai.controller;

import com.edumindai.service.DocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/dashboard") // all dashboard routes prefixed with /dashboard
public class DashboardController {

    private final DocumentService documentService;

    public DashboardController(DocumentService documentService) {
        this.documentService = documentService;
    }

    // GET /dashboard
    @GetMapping
    public String dashboard(Principal principal, Model model) {
        String username = principal.getName();
        model.addAttribute("documents", documentService.getUserDocuments(username));
        model.addAttribute("username", username);
        return "dashboard"; // dashboard.html view
    }

    // GET /dashboard/documents
    @GetMapping("/documents")
    public String documents(Principal principal, Model model) {
        String username = principal.getName();
        model.addAttribute("documents", documentService.getUserDocuments(username));
        model.addAttribute("username", username);
        return "dashboard"; // can be same view or different if needed
    }
}