package com.edumindai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AIService {

    @Value("${llm.provider:gemini}")
    private String provider;

    @Value("${llm.gemini.url}")
    private String geminiUrl;

    @Value("${llm.nvidia.url}")
    private String nvidiaUrl;

    @Value("${llm.nvidia.key}")
    private String nvidiaKey;

    @Value("${llm.nvidia.model:deepseek-ai/deepseek-v3.1}")
    private String nvidiaModel;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // =========================
    // SUMMARY
    // =========================
    public String generateSummary(String content) {

        if (isEmpty(content)) return "No content available.";

        content = trimContent(content);

        String prompt = """
You are an expert teacher.

Summarize the text in:
- 5 to 7 bullet points
- Very simple English
- No symbols like *, **, or markdown
- Only plain text

Text:
""" + content;

        return safeText(callLLM(prompt), "⚠️ Summary not available.");
    }

    // =========================
    // QUIZ
    // =========================
    public String generateQuiz(String content) {

        if (isEmpty(content)) return fallbackQuiz();

        content = trimContent(content);

        String prompt = """
You are a quiz generator.

Generate EXACTLY 5 MCQs.

STRICT RULES:
- Return ONLY valid JSON
- No explanation
- No extra text

FORMAT:
[
  {
    "question": "Question?",
    "options": ["A","B","C","D"],
    "correctAnswer": "A"
  }
]

Text:
""" + content;

        String response = callLLM(prompt);

        String cleaned = extractJsonArray(response);

        return (cleaned != null) ? cleaned : fallbackQuiz();
    }

    // =========================
    // CHAT (DEFAULT)
    // =========================
    public String answerQuestion(String content, String question) {

        if (isEmpty(question)) return "Please ask a valid question.";
        if (isEmpty(content)) return "No document content available.";

        content = trimContent(content);

        String prompt = """
You are a helpful teacher.

Answer clearly and simply.

Content:
""" + content + """

Question:
""" + question;

        return safeText(callLLM(prompt), "⚠️ I couldn't answer that.");
    }

    // =========================
    // CHAT WITH MODEL SUPPORT (FIXED)
    // =========================
    public String answerQuestionWithModel(String content, String question, String selectedProvider) {

        if (isEmpty(question)) return "Please ask a valid question.";
        if (isEmpty(content)) return "No document content available.";

        content = trimContent(content);

        String prompt = """
You are a helpful teacher.

Answer clearly and simply.

Content:
""" + content + """

Question:
""" + question;

        // Save original provider
        String originalProvider = this.provider;

        try {
            if (selectedProvider != null && !selectedProvider.isBlank()) {
                this.provider = selectedProvider;
            }

            return safeText(callLLM(prompt), "⚠️ I couldn't answer that.");

        } finally {
            // Restore original provider (important)
            this.provider = originalProvider;
        }
    }

    // =========================
    // KEYWORDS
    // =========================
    public String extractKeywords(String content) {

        if (isEmpty(content)) return "[]";

        content = trimContent(content);

        String prompt = """
Extract important keywords.

STRICT RULE:
- Return ONLY JSON array
- No explanation

FORMAT:
["keyword1","keyword2","keyword3"]

Text:
""" + content;

        String response = callLLM(prompt);

        String cleaned = extractJsonArray(response);

        return (cleaned != null) ? cleaned : "[]";
    }

    // =========================
    // ROUTER
    // =========================
    private String callLLM(String prompt) {

        if ("nvidia".equalsIgnoreCase(provider)) {
            return callNvidia(prompt);
        }

        return callGemini(prompt);
    }

    // =========================
    // GEMINI
    // =========================
    private String callGemini(String prompt) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> request = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(geminiUrl, entity, String.class);

            return extractGeminiText(response.getBody());

        } catch (Exception e) {
            log.error("Gemini error", e);
            return "";
        }
    }

    // =========================
    // NVIDIA
    // =========================
    private String callNvidia(String prompt) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(nvidiaKey);

            Map<String, Object> request = Map.of(
                    "model", nvidiaModel,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(nvidiaUrl, entity, String.class);

            return extractNvidiaText(response.getBody());

        } catch (Exception e) {
            log.error("NVIDIA error", e);
            return "";
        }
    }

    // =========================
    // PARSERS
    // =========================
    private String extractGeminiText(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            return root.path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text").asText("");
        } catch (Exception e) {
            return "";
        }
    }

    private String extractNvidiaText(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            return root.path("choices").path(0)
                    .path("message").path("content").asText("");
        } catch (Exception e) {
            return "";
        }
    }

    // =========================
    // JSON CLEANER
    // =========================
    private String extractJsonArray(String response) {

        if (response == null) return null;

        int start = response.indexOf("[");
        int end = response.lastIndexOf("]");

        if (start != -1 && end != -1 && end > start) {
            return response.substring(start, end + 1);
        }

        return null;
    }

    // =========================
    // FALLBACK
    // =========================
    private String fallbackQuiz() {
        return """
[
  {
    "question": "Sample Question",
    "options": ["A","B","C","D"],
    "correctAnswer": "A"
  }
]
""";
    }

    // =========================
    // UTIL
    // =========================
    private String safeText(String text, String fallback) {
        if (text == null || text.isBlank()) return fallback;

        return text.replaceAll("\\*+", "")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String trimContent(String content) {
        return content.length() > 3000 ? content.substring(0, 3000) : content;
    }

    private boolean isEmpty(String s) {
        return s == null || s.isBlank();
    }
}