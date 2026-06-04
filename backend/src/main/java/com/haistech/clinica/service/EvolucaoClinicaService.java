package com.haistech.clinica.service;

import com.haistech.clinica.dto.EvolucaoRequest;
import com.haistech.clinica.dto.EvolucaoResponse;
import com.haistech.clinica.dto.PageResponse;
import com.haistech.clinica.entity.EvolucaoClinica;
import com.haistech.clinica.entity.Paciente;
import com.haistech.clinica.exception.ResourceNotFoundException;
import com.haistech.clinica.messaging.EvolucaoEventPublisher;
import com.haistech.clinica.repository.EvolucaoClinicaRepository;
import com.haistech.clinica.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvolucaoClinicaService {

    private final EvolucaoClinicaRepository evolucaoRepository;
    private final PacienteRepository pacienteRepository;
    private final EvolucaoEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public PageResponse<EvolucaoResponse> listarPorPaciente(Long pacienteId, int page, int size) {
        garantirPacienteExiste(pacienteId);
        PageRequest pageable = PageRequest.of(page, size, Sort.by("criadoEm").descending());
        Page<EvolucaoResponse> resultado = evolucaoRepository
                .findByPacienteIdOrderByCriadoEmDesc(pacienteId, pageable)
                .map(EvolucaoResponse::from);
        return PageResponse.from(resultado);
    }

    @Transactional(readOnly = true)
    public EvolucaoResponse buscarPorId(Long id) {
        return EvolucaoResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<EvolucaoResponse> historico(Long pacienteId) {
        garantirPacienteExiste(pacienteId);
        return evolucaoRepository.findHistoricoCompleto(pacienteId)
                .stream()
                .map(EvolucaoResponse::from)
                .toList();
    }

    @Transactional
    public EvolucaoResponse criar(Long pacienteId, EvolucaoRequest request) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado: id=" + pacienteId));

        EvolucaoClinica evolucao = EvolucaoClinica.builder()
                .paciente(paciente)
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .tipo(request.getTipo() != null ? request.getTipo() : EvolucaoClinica.TipoEvolucao.CONSULTA)
                .profissionalResponsavel(request.getProfissionalResponsavel())
                .prescricao(request.getPrescricao())
                .build();

        evolucao = evolucaoRepository.save(evolucao);
        log.info("Evolução criada: id={}, pacienteId={}", evolucao.getId(), pacienteId);

        // Publica evento assíncrono para o RabbitMQ (Etapa 3)
        eventPublisher.publicar(evolucao);

        return EvolucaoResponse.from(evolucao);
    }


    private EvolucaoClinica findOrThrow(Long id) {
        return evolucaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evolução clínica não encontrada: id=" + id));
    }

    private void garantirPacienteExiste(Long pacienteId) {
        if (!pacienteRepository.existsById(pacienteId)) {
            throw new ResourceNotFoundException("Paciente não encontrado: id=" + pacienteId);
        }
    }
}
