package com.translator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.translator.config.Config;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public class GroqService implements AIService {

    private static final String API_KEY = Config.get("groq.api.key");
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    private ObjectMapper mapper = new ObjectMapper();

    @Override
    public String translateToDarija(String englishText) throws Exception {

        String prompt = "Translate to Moroccan Darija (provide Latin and Arabic scripts): " + englishText;

        String requestBody = "{"
                + "\"model\": \"" + MODEL + "\","
                + "\"messages\": ["
                + "  {\"role\": \"user\", \"content\": \"" + prompt.replace("\"", "\\\"") + "\"}"
                + "]"
                + "}";

        try (CloseableHttpClient client = HttpClients.createDefault()) {

            HttpPost request = new HttpPost(API_URL);
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Authorization", "Bearer " + API_KEY);
            request.setEntity(new StringEntity(requestBody, "UTF-8"));

            try (CloseableHttpResponse response = client.execute(request)) {

                String body = EntityUtils.toString(response.getEntity());

                System.out.println("[GROQ] Status: " + response.getStatusLine().getStatusCode());
                System.out.println("[GROQ] Response: " + body);

                if (response.getStatusLine().getStatusCode() != 200) {
                    throw new RuntimeException("Groq API error: " + body);
                }

                JsonNode root = mapper.readTree(body);
                return root
                        .get("choices")
                        .get(0)
                        .get("message")
                        .get("content")
                        .asText();
            }
        }
    }

    @Override
    public String getServiceName() {
        return "Groq (Llama 3.3)";
    }
}