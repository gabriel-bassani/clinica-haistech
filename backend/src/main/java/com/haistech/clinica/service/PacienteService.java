package com.haistech.clinica.service;

import com.haistech.clinica.dto.PacienteRequest;
import com.haistech.clinica.dto.PacienteResponse;
import com.haistech.clinica.dto.PageResponse;
import com.haistech.clinica.entity.Paciente;
import com.haistech.clinica.exception.BusinessException;
import com.haistech.clinica.exception.ResourceNotFoundException;
import com.haistech.clinica.repository.EvolucaoClinicaRepository;
import com.haistech.clinica.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final EvolucaoClinicaRepository evolucaoRepository;

    @Transactional(readOnly = true)
    public PageResponse<PacienteResponse> listar(String busca, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("nome").ascending());
        Page<PacienteResponse> resultado = pacienteRepository
                .buscarPorFiltro(busca, pageable)
                .map(p -> PacienteResponse.fromComContagem(p,
                        evolucaoRepository.countByPacienteId(p.getId())));
        return PageResponse.from(resultado);
    }

    @Transactional(readOnly = true)
    public PacienteResponse buscarPorId(Long id) {
        Paciente paciente = findOrThrow(id);
        long total = evolucaoRepository.countByPacienteId(id);
        return PacienteResponse.fromComContagem(paciente, total);
    }

    @Transactional
    public PacienteResponse criar(PacienteRequest request) {
        if (pacienteRepository.existsByCpf(request.getCpf())) {
            throw new BusinessException("Já existe um paciente cadastrado com o CPF " + request.getCpf());
        }
        Paciente paciente = mapRequestToEntity(new Paciente(), request);
        paciente = pacienteRepository.save(paciente);
        log.info("Paciente criado: id={}, nome={}", paciente.getId(), paciente.getNome());
        return PacienteResponse.from(paciente);
    }

    @Transactional
    public PacienteResponse atualizar(Long id, PacienteRequest request) {
        Paciente paciente = findOrThrow(id);
        if (pacienteRepository.existsByCpfAndIdNot(request.getCpf(), id)) {
            throw new BusinessException("CPF " + request.getCpf() + " já está em uso por outro paciente");
        }
        mapRequestToEntity(paciente, request);
        paciente = pacienteRepository.save(paciente);
        log.info("Paciente atualizado: id={}", id);
        return PacienteResponse.from(paciente);
    }

    @Transactional
    public void excluir(Long id) {
        Paciente paciente = findOrThrow(id);
        pacienteRepository.delete(paciente);
        log.info("Paciente excluído: id={}", id);
    }


    private Paciente findOrThrow(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado: id=" + id));
    }

    private Paciente mapRequestToEntity(Paciente p, PacienteRequest r) {
        p.setNome(r.getNome());
        p.setDataNascimento(r.getDataNascimento());
        p.setCpf(r.getCpf());
        p.setEmail(r.getEmail());
        p.setTelefone(r.getTelefone());
        p.setEndereco(r.getEndereco());
        p.setTipoSanguineo(r.getTipoSanguineo());
        p.setAlergias(r.getAlergias());
        return p;
    }
}
