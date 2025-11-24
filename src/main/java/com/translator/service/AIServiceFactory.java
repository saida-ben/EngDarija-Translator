package com.translator.service;

import com.translator.config.Config;

public class AIServiceFactory {

    public static AIService getService() {
        String activeService = Config.get("ai.service.active");
        
        if (activeService == null || activeService.isEmpty()) {
            activeService = "groq"; // Par défaut
        }

        switch (activeService.toLowerCase()) {
            case "groq":
                return new GroqService();
            case "mistral":
                return new MistralService();
            default:
                throw new IllegalArgumentException("Service inconnu: " + activeService + 
                    ". Utilisez: groq, deepseek, ou gemini");
        }
    }

    public static AIService getService(String serviceName) {
        switch (serviceName.toLowerCase()) {
            case "groq":
                return new GroqService();
            case "mistral":
                return new MistralService();
            default:
                throw new IllegalArgumentException("Service inconnu: " + serviceName);
        }
    }
}