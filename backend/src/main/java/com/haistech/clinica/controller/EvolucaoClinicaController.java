package com.haistech.clinica.controller;

import com.haistech.clinica.dto.EvolucaoRequest;
import com.haistech.clinica.dto.EvolucaoResponse;
import com.haistech.clinica.dto.PageResponse;
import com.haistech.clinica.service.EvolucaoClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes/{pacienteId}/evolucoes")
@RequiredArgsConstructor
public class EvolucaoClinicaController {

    private final EvolucaoClinicaService evolucaoService;

    /**
     * GET /api/pacientes/{pacienteId}/evolucoes?page=0&size=10
     * Lista paginada de evoluções de um paciente.
     */
    @GetMapping
    public ResponseEntity<PageResponse<EvolucaoResponse>> listar(
            @PathVariable Long pacienteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(evolucaoService.listarPorPaciente(pacienteId, page, size));
    }

    /**
     * GET /api/pacientes/{pacienteId}/evolucoes/historico
     * Retorna o histórico clínico completo (sem paginação, para exibição e LLM).
     */
    @GetMapping("/historico")
    public ResponseEntity<List<EvolucaoResponse>> historico(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(evolucaoService.historico(pacienteId));
    }

    /**
     * GET /api/pacientes/{pacienteId}/evolucoes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<EvolucaoResponse> buscarPorId(
            @PathVariable Long pacienteId,
            @PathVariable Long id) {
        return ResponseEntity.ok(evolucaoService.buscarPorId(id));
    }

    /**
     * POST /api/pacientes/{pacienteId}/evolucoes
     * Registra nova evolução e dispara evento assíncrono (notificação).
     */
    @PostMapping
    public ResponseEntity<EvolucaoResponse> criar(
            @PathVariable Long pacienteId,
            @Valid @RequestBody EvolucaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evolucaoService.criar(pacienteId, request));
    }
}
