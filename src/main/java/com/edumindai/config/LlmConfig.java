package com.edumindai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "llm")
public class LlmConfig {
    private String provider = "gemini";
    private GeminiConfig gemini = new GeminiConfig();
    private NvidiaConfig nvidia = new NvidiaConfig();

    // Getters/Setters
    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public GeminiConfig getGemini() {
        return gemini;
    }

    public void setGemini(GeminiConfig gemini) {
        this.gemini = gemini;
    }

    public NvidiaConfig getNvidia() {
        return nvidia;
    }

    public void setNvidia(NvidiaConfig nvidia) {
        this.nvidia = nvidia;
    }

    public static class GeminiConfig {
        private String url;
        private String model = "gemini-2.5-flash";

        // Getters/Setters
        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }

    public static class NvidiaConfig {
        private String url;
        private String key;
        private String model = "deepseek-ai/deepseek-v3.1";

        // Getters/Setters
        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }
}
