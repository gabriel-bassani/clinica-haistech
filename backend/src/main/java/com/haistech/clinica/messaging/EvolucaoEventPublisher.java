package com.haistech.clinica.messaging;

import com.haistech.clinica.config.RabbitMQConfig;
import com.haistech.clinica.entity.EvolucaoClinica;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class EvolucaoEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publicar(EvolucaoClinica evolucao) {
        EvolucaoCriadaEvent event = EvolucaoCriadaEvent.from(evolucao);

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_CLINICA,
            RabbitMQConfig.ROUTING_EVOLUCAO,
            event
        );

        log.info("Evento publicado no RabbitMQ: evolucaoId={}, paciente={}",
            event.getEvolucaoId(), event.getPacienteNome());
    }
}
