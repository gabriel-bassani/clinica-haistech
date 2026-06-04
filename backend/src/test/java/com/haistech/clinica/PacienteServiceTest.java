package com.haistech.clinica;

import com.haistech.clinica.dto.PacienteRequest;
import com.haistech.clinica.dto.PacienteResponse;
import com.haistech.clinica.entity.Paciente;
import com.haistech.clinica.exception.BusinessException;
import com.haistech.clinica.exception.ResourceNotFoundException;
import com.haistech.clinica.repository.EvolucaoClinicaRepository;
import com.haistech.clinica.repository.PacienteRepository;
import com.haistech.clinica.service.PacienteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock PacienteRepository pacienteRepository;
    @Mock EvolucaoClinicaRepository evolucaoRepository;
    @InjectMocks PacienteService service;

    @Test
    void deveCriarPacienteComSucesso() {
        PacienteRequest request = buildRequest("12345678901");
        when(pacienteRepository.existsByCpf("12345678901")).thenReturn(false);
        Paciente salvo = buildPaciente(1L, "12345678901");
        when(pacienteRepository.save(any(Paciente.class))).thenReturn(salvo);

        PacienteResponse response = service.criar(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNome()).isEqualTo("João Silva");
        verify(pacienteRepository).save(any(Paciente.class));
    }

    @Test
    void deveLancarExcecaoQuandoCpfDuplicado() {
        PacienteRequest request = buildRequest("12345678901");
        when(pacienteRepository.existsByCpf("12345678901")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("12345678901");
    }

    @Test
    void deveLancarExcecaoQuandoPacienteNaoEncontrado() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }


    private PacienteRequest buildRequest(String cpf) {
        PacienteRequest r = new PacienteRequest();
        r.setNome("João Silva");
        r.setDataNascimento(LocalDate.of(1990, 1, 1));
        r.setCpf(cpf);
        r.setEmail("joao@email.com");
        return r;
    }

    private Paciente buildPaciente(Long id, String cpf) {
        return Paciente.builder()
                .id(id)
                .nome("João Silva")
                .dataNascimento(LocalDate.of(1990, 1, 1))
                .cpf(cpf)
                .email("joao@email.com")
                .build();
    }
}
