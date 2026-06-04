package com.haistech.clinica.messaging;

import com.haistech.clinica.entity.EvolucaoClinica;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvolucaoCriadaEvent implements Serializable {

    private Long evolucaoId;
    private Long pacienteId;
    private String pacienteNome;
    private String titulo;
    private String tipo;
    private String profissionalResponsavel;
    private LocalDateTime criadoEm;

    public static EvolucaoCriadaEvent from(EvolucaoClinica e) {
        return EvolucaoCriadaEvent.builder()
                .evolucaoId(e.getId())
                .pacienteId(e.getPaciente().getId())
                .pacienteNome(e.getPaciente().getNome())
                .titulo(e.getTitulo())
                .tipo(e.getTipo().name())
                .profissionalResponsavel(e.getProfissionalResponsavel())
                .criadoEm(e.getCriadoEm())
                .build();
    }
}
