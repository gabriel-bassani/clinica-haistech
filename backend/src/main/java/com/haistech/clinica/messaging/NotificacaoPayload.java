package com.haistech.clinica.messaging;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificacaoPayload {

    public enum Nivel { INFO, ATENCAO, URGENTE }

    private String titulo;
    private String mensagem;
    private Nivel nivel;
    private Long pacienteId;
    private String pacienteNome;
    private Long evolucaoId;
    private LocalDateTime timestamp;

    public static NotificacaoPayload from(EvolucaoCriadaEvent event) {
        String mensagem = String.format(
            "Nova evolução registrada para %s: %s",
            event.getPacienteNome(),
            event.getTitulo()
        );

        Nivel nivel = switch (event.getTipo()) {
            case "EMERGENCIA" -> Nivel.URGENTE;
            case "PROCEDIMENTO", "EXAME" -> Nivel.ATENCAO;
            default -> Nivel.INFO;
        };

        return NotificacaoPayload.builder()
                .titulo("Nova Evolução Clínica")
                .mensagem(mensagem)
                .nivel(nivel)
                .pacienteId(event.getPacienteId())
                .pacienteNome(event.getPacienteNome())
                .evolucaoId(event.getEvolucaoId())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
