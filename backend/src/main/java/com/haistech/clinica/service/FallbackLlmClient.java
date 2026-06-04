package com.haistech.clinica.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnMissingBean(OpenAiLlmClient.class)
public class FallbackLlmClient implements LlmClient {

    @Override
    public String completar(String prompt) {
        log.warn("LLM real não configurado (OPENAI_API_KEY ausente). Retornando resumo simulado.");
        return "[Modo demo] Configure a variável OPENAI_API_KEY para habilitar resumos reais. " +
               "O histórico clínico foi recebido e seria processado pela IA em produção.";
    }
}
