package com.haistech.clinica;

import com.haistech.clinica.messaging.EvolucaoCriadaEvent;
import com.haistech.clinica.messaging.NotificacaoConsumer;
import com.haistech.clinica.messaging.NotificacaoPayload;
import com.haistech.clinica.service.NotificacaoService;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoConsumerTest {

    @Mock SimpMessagingTemplate messagingTemplate;
    @Mock NotificacaoService notificacaoService;
    @Mock Channel channel;
    @InjectMocks NotificacaoConsumer consumer;

    @Test
    void deveProcessarEventoEEnviarNotificacao() throws IOException {
        EvolucaoCriadaEvent event = EvolucaoCriadaEvent.builder()
                .evolucaoId(1L)
                .pacienteId(10L)
                .pacienteNome("Maria Souza")
                .titulo("Consulta de rotina")
                .tipo("CONSULTA")
                .criadoEm(LocalDateTime.now())
                .build();

        consumer.consumir(event, channel, 1L);

        verify(notificacaoService).salvar(any(NotificacaoPayload.class));

        ArgumentCaptor<String> topicoCaptor = ArgumentCaptor.forClass(String.class);
        verify(messagingTemplate, atLeast(1))
                .convertAndSend(topicoCaptor.capture(), any(NotificacaoPayload.class));
        assertThat(topicoCaptor.getAllValues()).contains("/topic/notificacoes");

        verify(channel).basicAck(1L, false);
        verify(channel, never()).basicNack(anyLong(), anyBoolean(), anyBoolean());
    }

    @Test
    void deveEnviarNackQuandoOcorreErro() throws IOException {
        EvolucaoCriadaEvent event = EvolucaoCriadaEvent.builder()
                .evolucaoId(2L).pacienteId(20L).pacienteNome("Carlos")
                .titulo("Emergência").tipo("EMERGENCIA")
                .criadoEm(LocalDateTime.now()).build();

        doThrow(new RuntimeException("WebSocket indisponível"))
                .when(messagingTemplate).convertAndSend(anyString(), any(NotificacaoPayload.class));

        consumer.consumir(event, channel, 2L);

        verify(channel).basicNack(2L, false, false);
        verify(channel, never()).basicAck(anyLong(), anyBoolean());
    }

    @Test
    void deveDefinirNivelUrgenteParaEmergencia() throws IOException {
        EvolucaoCriadaEvent event = EvolucaoCriadaEvent.builder()
                .evolucaoId(3L).pacienteId(30L).pacienteNome("Ana")
                .titulo("Parada cardíaca").tipo("EMERGENCIA")
                .criadoEm(LocalDateTime.now()).build();

        consumer.consumir(event, channel, 3L);

        ArgumentCaptor<NotificacaoPayload> captor = ArgumentCaptor.forClass(NotificacaoPayload.class);
        verify(notificacaoService).salvar(captor.capture());
        assertThat(captor.getValue().getNivel()).isEqualTo(NotificacaoPayload.Nivel.URGENTE);
    }
}
