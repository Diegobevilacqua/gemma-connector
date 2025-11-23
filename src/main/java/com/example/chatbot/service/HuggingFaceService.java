package com.example.chatbot.service;

import com.example.chatbot.dto.HuggingFaceRequest;
import com.example.chatbot.dto.HuggingFaceResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HuggingFaceService {

    @Value("${huggingface.api.url}")
    private String apiUrl;

    @Value("${huggingface.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public HuggingFaceService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getResponse(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HuggingFaceRequest.Message message = new HuggingFaceRequest.Message("user", prompt);
        HuggingFaceRequest request = new HuggingFaceRequest("meta-llama/Meta-Llama-3-8B-Instruct", java.util.Collections.singletonList(message));
        HttpEntity<HuggingFaceRequest> entity = new HttpEntity<>(request, headers);

        try {
            HuggingFaceResponse response = restTemplate.postForObject(apiUrl, entity, HuggingFaceResponse.class);
            
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                return response.getChoices().get(0).getMessage().getContent();
            }
            return "Error: Empty response from model";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error calling Hugging Face API: " + e.getMessage();
        }
    }
}

