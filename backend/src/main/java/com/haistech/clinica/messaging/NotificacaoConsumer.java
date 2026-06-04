package com.haistech.clinica.messaging;

import com.haistech.clinica.config.RabbitMQConfig;
import com.haistech.clinica.service.NotificacaoService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacaoConsumer {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificacaoService notificacaoService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_EVOLUCAO, ackMode = "MANUAL")
    public void consumir(
            EvolucaoCriadaEvent event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {

        log.info("Evento recebido: evolucaoId={}, paciente={}",
            event.getEvolucaoId(), event.getPacienteNome());

        try {
            NotificacaoPayload notificacao = NotificacaoPayload.from(event);

            notificacaoService.salvar(notificacao);

            messagingTemplate.convertAndSend("/topic/notificacoes", notificacao);

            messagingTemplate.convertAndSend(
                "/topic/pacientes/" + event.getPacienteId() + "/notificacoes",
                notificacao
            );

            channel.basicAck(deliveryTag, false);

            log.info("Notificação enviada: nivel={}, paciente={}",
                notificacao.getNivel(), event.getPacienteNome());

        } catch (Exception e) {
            log.error("Erro ao processar evento: {}", e.getMessage(), e);
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
