package com.haistech.clinica.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_CLINICA    = "clinica.exchange";
    public static final String QUEUE_EVOLUCAO      = "clinica.evolucao.queue";
    public static final String QUEUE_EVOLUCAO_DLQ  = "clinica.evolucao.dlq";
    public static final String ROUTING_EVOLUCAO    = "evolucao.criada";

    @Bean
    TopicExchange clinicaExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_CLINICA)
                .durable(true)
                .build();
    }

    @Bean
    Queue evolucaoDlq() {
        return QueueBuilder.durable(QUEUE_EVOLUCAO_DLQ).build();
    }

    @Bean
    Queue evolucaoQueue() {
        return QueueBuilder.durable(QUEUE_EVOLUCAO)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", QUEUE_EVOLUCAO_DLQ)
                .withArgument("x-message-ttl", 86_400_000)
                .build();
    }

    @Bean
    Binding evolucaoBinding(Queue evolucaoQueue, TopicExchange clinicaExchange) {
        return BindingBuilder
                .bind(evolucaoQueue)
                .to(clinicaExchange)
                .with(ROUTING_EVOLUCAO);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
