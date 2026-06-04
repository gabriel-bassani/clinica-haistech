package com.haistech.clinica.service;

import com.haistech.clinica.service.OpenAiDtos.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(name = "openai.api-key", matchIfMissing = false)
public class OpenAiLlmClient implements LlmClient {

    private final WebClient webClient;
    private final String model;
    private final String apiKey;

    public OpenAiLlmClient(
            @Value("${openai.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${openai.model:gpt-4o-mini}") String model,
            @Value("${openai.api-key}") String apiKey) {

        this.model = model;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public String completar(String prompt) {
        ChatRequest request = new ChatRequest();
        request.setModel(model);
        request.setMax_tokens(1000);
        request.setTemperature(0.3);
        request.setMessages(List.of(
            OpenAiDtos.Message.system(
                "Você é um assistente médico especializado em resumir históricos clínicos. " +
                "Responda sempre em português brasileiro, de forma clara e objetiva."
            ),
            OpenAiDtos.Message.user(prompt)
        ));

        try {
            ChatResponse response = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ChatResponse.class)
                    .block();

            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                throw new RuntimeException("Resposta vazia da OpenAI");
            }

            String texto = response.getChoices().get(0).getMessage().getContent();
            log.info("OpenAI respondeu: {} tokens usados", response.getUsage().getTotal_tokens());
            return texto;

        } catch (WebClientResponseException e) {
            log.error("Erro na API OpenAI: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Erro ao comunicar com a OpenAI: " + e.getMessage());
        }
    }
}
