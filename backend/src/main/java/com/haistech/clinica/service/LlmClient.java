package com.haistech.clinica.service;


public interface LlmClient {
    /**
     * Envia um prompt e retorna o texto gerado pelo modelo.
     *
     * @param prompt texto completo a enviar ao modelo
     * @return resposta em texto plano
     */
    String completar(String prompt);
}
