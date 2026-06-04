package com.haistech.clinica.controller;

import com.haistech.clinica.dto.ResumoIaResponse;
import com.haistech.clinica.repository.PacienteRepository;
import com.haistech.clinica.service.ResumoClinicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pacientes/{pacienteId}/resumo-ia")
@RequiredArgsConstructor
public class ResumoClinicoController {

    private final ResumoClinicoService resumoService;
    private final PacienteRepository pacienteRepository;

    /**
     * POST /api/pacientes/{pacienteId}/resumo-ia
     *
     * Gera um resumo clínico do paciente usando LLM.
     * Pode levar alguns segundos dependendo da latência da API do provedor.
     *
     * Retorna 200 com o resumo em texto.
     * Retorna 404 se o paciente não existir.
     * Retorna 409 se o paciente não tiver evoluções.
     */
    @PostMapping
    public ResponseEntity<ResumoIaResponse> gerarResumo(@PathVariable Long pacienteId) {
        String resumo = resumoService.gerarResumo(pacienteId);

        String nomePaciente = pacienteRepository.findById(pacienteId)
                .map(p -> p.getNome())
                .orElse("Paciente");

        return ResponseEntity.ok(ResumoIaResponse.of(pacienteId, nomePaciente, resumo));
    }
}
