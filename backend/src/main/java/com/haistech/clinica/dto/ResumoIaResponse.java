package com.haistech.clinica.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ResumoIaResponse {
    private Long pacienteId;
    private String pacienteNome;
    private String resumo;
    private LocalDateTime geradoEm;

    public static ResumoIaResponse of(Long id, String nome, String resumo) {
        return ResumoIaResponse.builder()
                .pacienteId(id)
                .pacienteNome(nome)
                .resumo(resumo)
                .geradoEm(LocalDateTime.now())
                .build();
    }
}
