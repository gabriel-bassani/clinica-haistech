package com.haistech.clinica;

import com.haistech.clinica.entity.EvolucaoClinica;
import com.haistech.clinica.entity.Paciente;
import com.haistech.clinica.exception.BusinessException;
import com.haistech.clinica.exception.ResourceNotFoundException;
import com.haistech.clinica.repository.EvolucaoClinicaRepository;
import com.haistech.clinica.repository.PacienteRepository;
import com.haistech.clinica.service.LlmClient;
import com.haistech.clinica.service.ResumoClinicoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumoClinicoServiceTest {

    @Mock PacienteRepository pacienteRepository;
    @Mock EvolucaoClinicaRepository evolucaoRepository;
    @Mock LlmClient llmClient;
    @InjectMocks ResumoClinicoService service;

    @Test
    void deveGerarResumoComSucesso() {
        Paciente paciente = buildPaciente();
        EvolucaoClinica evolucao = buildEvolucao(paciente);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(evolucaoRepository.findTop5ByPacienteIdOrderByCriadoEmDesc(1L))
            .thenReturn(List.of(evolucao));
        when(llmClient.completar(anyString())).thenReturn("Resumo clínico gerado pela IA.");

        String resultado = service.gerarResumo(1L);

        assertThat(resultado).isEqualTo("Resumo clínico gerado pela IA.");
        verify(llmClient).completar(anyString());
    }

    @Test
    void promptDeveConterDadosDosPacienteEEvolucao() {
        Paciente paciente = buildPaciente();
        paciente.setAlergias("Penicilina");
        EvolucaoClinica evolucao = buildEvolucao(paciente);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(evolucaoRepository.findTop5ByPacienteIdOrderByCriadoEmDesc(1L))
            .thenReturn(List.of(evolucao));
        when(llmClient.completar(anyString())).thenReturn("ok");

        service.gerarResumo(1L);

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(llmClient).completar(promptCaptor.capture());

        String prompt = promptCaptor.getValue();
        assertThat(prompt).contains("João Silva");
        assertThat(prompt).contains("Penicilina");
        assertThat(prompt).contains("Consulta de rotina");
        assertThat(prompt).contains("Situação geral");
    }

    @Test
    void deveLancarExcecaoSemEvolucoes() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(buildPaciente()));
        when(evolucaoRepository.findTop5ByPacienteIdOrderByCriadoEmDesc(1L))
            .thenReturn(List.of());

        assertThatThrownBy(() -> service.gerarResumo(1L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("evoluções");

        verifyNoInteractions(llmClient);
    }

    @Test
    void deveLancarExcecaoPacienteNaoEncontrado() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.gerarResumo(99L))
            .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(llmClient);
    }


    private Paciente buildPaciente() {
        return Paciente.builder()
                .id(1L)
                .nome("João Silva")
                .dataNascimento(LocalDate.of(1985, 3, 10))
                .cpf("12345678901")
                .build();
    }

    private EvolucaoClinica buildEvolucao(Paciente paciente) {
        return EvolucaoClinica.builder()
                .id(1L)
                .paciente(paciente)
                .titulo("Consulta de rotina")
                .descricao("Paciente apresentou pressão arterial elevada.")
                .tipo(EvolucaoClinica.TipoEvolucao.CONSULTA)
                .profissionalResponsavel("Dra. Ana Souza")
                .criadoEm(LocalDateTime.now())
                .build();
    }
}
