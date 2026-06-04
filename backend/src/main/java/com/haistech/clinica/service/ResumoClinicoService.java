package com.haistech.clinica.service;

import com.haistech.clinica.entity.EvolucaoClinica;
import com.haistech.clinica.entity.Paciente;
import com.haistech.clinica.exception.BusinessException;
import com.haistech.clinica.exception.ResourceNotFoundException;
import com.haistech.clinica.repository.EvolucaoClinicaRepository;
import com.haistech.clinica.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumoClinicoService {

    private final PacienteRepository pacienteRepository;
    private final EvolucaoClinicaRepository evolucaoRepository;
    private final LlmClient llmClient;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int MAX_EVOLUCOES_PROMPT = 10;

    @Transactional(readOnly = true)
    public String gerarResumo(Long pacienteId) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado: id=" + pacienteId));

        List<EvolucaoClinica> evolucoes = evolucaoRepository
                .findTop5ByPacienteIdOrderByCriadoEmDesc(pacienteId);

        List<EvolucaoClinica> amostra = evolucoes.stream()
                .limit(MAX_EVOLUCOES_PROMPT)
                .collect(Collectors.toList());

        if (amostra.isEmpty()) {
            throw new BusinessException("O paciente não possui evoluções clínicas para resumir.");
        }

        String prompt = montarPrompt(paciente, amostra);
        log.info("Gerando resumo IA para pacienteId={}, evolucoes={}", pacienteId, amostra.size());

        return llmClient.completar(prompt);
    }


    private String montarPrompt(Paciente paciente, List<EvolucaoClinica> evolucoes) {
        StringBuilder sb = new StringBuilder();

        sb.append("## Dados do paciente\n");
        sb.append("- Nome: ").append(paciente.getNome()).append("\n");
        sb.append("- Idade: ").append(calcularIdade(paciente)).append(" anos\n");

        if (paciente.getTipoSanguineo() != null) {
            sb.append("- Tipo sanguíneo: ").append(paciente.getTipoSanguineo().getDisplay()).append("\n");
        }
        if (paciente.getAlergias() != null && !paciente.getAlergias().isBlank()) {
            sb.append("- Alergias: ").append(paciente.getAlergias()).append("\n");
        }

        sb.append("\n## Histórico clínico recente (").append(evolucoes.size()).append(" registros)\n\n");

        for (int i = 0; i < evolucoes.size(); i++) {
            EvolucaoClinica e = evolucoes.get(i);
            sb.append("### Registro ").append(i + 1).append("\n");
            sb.append("- Data: ").append(e.getCriadoEm().format(FMT)).append("\n");
            sb.append("- Tipo: ").append(e.getTipo().name()).append("\n");
            sb.append("- Título: ").append(e.getTitulo()).append("\n");

            if (e.getProfissionalResponsavel() != null) {
                sb.append("- Profissional: ").append(e.getProfissionalResponsavel()).append("\n");
            }

            sb.append("- Descrição: ").append(e.getDescricao()).append("\n");

            if (e.getPrescricao() != null && !e.getPrescricao().isBlank()) {
                sb.append("- Prescrição: ").append(e.getPrescricao()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("## Tarefa\n");
        sb.append("Com base nas informações acima, gere um resumo clínico objetivo e estruturado contendo:\n");
        sb.append("1. **Situação geral do paciente** (2-3 frases)\n");
        sb.append("2. **Principais ocorrências recentes** (lista com os pontos mais relevantes)\n");
        sb.append("3. **Medicamentos ou condutas em uso** (se houver)\n");
        sb.append("4. **Pontos de atenção** (alergias, condições crônicas, riscos identificados)\n");
        sb.append("\nSeja direto, use linguagem clínica adequada e evite repetir dados óbvios.");

        return sb.toString();
    }

    private int calcularIdade(Paciente paciente) {
        return java.time.Period.between(
            paciente.getDataNascimento(),
            java.time.LocalDate.now()
        ).getYears();
    }
}
