package com.unitech.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.unitech.notification_service.event.Messaging;

@Configuration
public class RabbitConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public TopicExchange rendezVousExchange() {
        return new TopicExchange(Messaging.EXCHANGE, true, false);
    }

    /** File durable du consommateur ; les messages rejetés après les tentatives vont en file morte (DLQ). */
    @Bean
    public Queue notificationsQueue() {
        return QueueBuilder.durable(Messaging.QUEUE)
                .deadLetterExchange(Messaging.DLX)
                .deadLetterRoutingKey(Messaging.DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding notificationsBinding() {
        return BindingBuilder.bind(notificationsQueue()).to(rendezVousExchange()).with(Messaging.BINDING_PATTERN);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(Messaging.DLX, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(Messaging.DLQ).build();
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(Messaging.DLQ_ROUTING_KEY);
    }
}
