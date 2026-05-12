package com.todo.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE      = "todo.topic";
    public static final String QUEUE_AUDIT   = "todo.audit.log";
    public static final String QUEUE_REMINDER = "todo.reminder";
    public static final String KEY_AUDIT     = "todo.audit.log";
    public static final String KEY_REMINDER  = "todo.reminder";

    @Bean
    public TopicExchange todoExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue auditQueue() {
        return QueueBuilder.durable(QUEUE_AUDIT).build();
    }

    @Bean
    public Queue reminderQueue() {
        return QueueBuilder.durable(QUEUE_REMINDER).build();
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, TopicExchange todoExchange) {
        return BindingBuilder.bind(auditQueue).to(todoExchange).with(KEY_AUDIT);
    }

    @Bean
    public Binding reminderBinding(Queue reminderQueue, TopicExchange todoExchange) {
        return BindingBuilder.bind(reminderQueue).to(todoExchange).with(KEY_REMINDER);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
