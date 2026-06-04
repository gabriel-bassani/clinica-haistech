package com.haistech.clinica.dto;

import com.haistech.clinica.entity.EvolucaoClinica;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EvolucaoResponse {

    private Long id;
    private Long pacienteId;
    private String pacienteNome;
    private String titulo;
    private String descricao;
    private String tipo;
    private String profissionalResponsavel;
    private String prescricao;
    private String resumoIa;
    private LocalDateTime criadoEm;

    public static EvolucaoResponse from(EvolucaoClinica e) {
        return EvolucaoResponse.builder()
                .id(e.getId())
                .pacienteId(e.getPaciente().getId())
                .pacienteNome(e.getPaciente().getNome())
                .titulo(e.getTitulo())
                .descricao(e.getDescricao())
                .tipo(e.getTipo().name())
                .profissionalResponsavel(e.getProfissionalResponsavel())
                .prescricao(e.getPrescricao())
                .resumoIa(e.getResumoIa())
                .criadoEm(e.getCriadoEm())
                .build();
    }
}
