package com.hospital.patient.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    @Value("${hospital.rabbitmq.exchange:hospital.patient.exchange}")
    private String exchangeName;

    @Value("${hospital.rabbitmq.queue:hospital.patient.queue}")
    private String queueName;

    @Value("${hospital.rabbitmq.routing-key:patient.routing.key}")
    private String routingKey;

    @Value("${hospital.rabbitmq.dlx:hospital.patient.dlx}")
    private String dlxName;

    @Value("${hospital.rabbitmq.dlq:hospital.patient.dlq}")
    private String dlqName;

    @Bean
    public DirectExchange patientExchange() {
        return new DirectExchange(exchangeName);
    }

    @Bean
    public Queue patientQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", dlxName);
        args.put("x-dead-letter-routing-key", dlqName);
        return QueueBuilder.durable(queueName).withArguments(args).build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(dlqName).build();
    }

    @Bean
    public Binding patientBinding(Queue patientQueue, DirectExchange patientExchange) {
        return BindingBuilder.bind(patientQueue).to(patientExchange).with(routingKey);
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(dlqName);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2JsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
}
