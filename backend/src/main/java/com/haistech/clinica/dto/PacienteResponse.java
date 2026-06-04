package com.haistech.clinica.dto;

import com.haistech.clinica.entity.Paciente;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Data
@Builder
public class PacienteResponse {

    private Long id;
    private String nome;
    private LocalDate dataNascimento;
    private Integer idade;
    private String cpf;
    private String email;
    private String telefone;
    private String endereco;
    private String tipoSanguineo;
    private String alergias;
    private Long totalEvolucoes;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public static PacienteResponse from(Paciente p) {
        return PacienteResponse.builder()
                .id(p.getId())
                .nome(p.getNome())
                .dataNascimento(p.getDataNascimento())
                .idade(Period.between(p.getDataNascimento(), LocalDate.now()).getYears())
                .cpf(p.getCpf())
                .email(p.getEmail())
                .telefone(p.getTelefone())
                .endereco(p.getEndereco())
                .tipoSanguineo(p.getTipoSanguineo() != null ? p.getTipoSanguineo().getDisplay() : null)
                .alergias(p.getAlergias())
                .criadoEm(p.getCriadoEm())
                .atualizadoEm(p.getAtualizadoEm())
                .build();
    }

    public static PacienteResponse fromComContagem(Paciente p, long totalEvolucoes) {
        PacienteResponse r = from(p);
        r.setTotalEvolucoes(totalEvolucoes);
        return r;
    }
}
