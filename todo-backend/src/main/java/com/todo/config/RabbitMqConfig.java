package com.todo.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE      = "todo.topic";
    public static final String DLX           = "todo.dlx";
    public static final String QUEUE_AUDIT   = "todo.audit.log";
    public static final String QUEUE_REMINDER = "todo.reminder";
    public static final String QUEUE_AUDIT_DLQ = "todo.audit.log.dlq";
    public static final String QUEUE_REMINDER_DLQ = "todo.reminder.dlq";
    public static final String KEY_AUDIT     = "todo.audit.log";
    public static final String KEY_REMINDER  = "todo.reminder";
    public static final String KEY_AUDIT_DLQ = "todo.audit.log.dlq";
    public static final String KEY_REMINDER_DLQ = "todo.reminder.dlq";

    @Bean
    public TopicExchange todoExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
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
    public Queue auditDeadLetterQueue() {
        return QueueBuilder.durable(QUEUE_AUDIT_DLQ).build();
    }

    @Bean
    public Queue reminderDeadLetterQueue() {
        return QueueBuilder.durable(QUEUE_REMINDER_DLQ).build();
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
    public Binding auditDeadLetterBinding(Queue auditDeadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(auditDeadLetterQueue).to(deadLetterExchange).with(KEY_AUDIT_DLQ);
    }

    @Bean
    public Binding reminderDeadLetterBinding(Queue reminderDeadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(reminderDeadLetterQueue).to(deadLetterExchange).with(KEY_REMINDER_DLQ);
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

    @Bean
    public MessageRecoverer deadLetterRecoverer(RabbitTemplate rabbitTemplate) {
        return (message, cause) -> {
            String consumerQueue = message.getMessageProperties().getConsumerQueue();
            String routingKey = QUEUE_REMINDER.equals(consumerQueue) ? KEY_REMINDER_DLQ : KEY_AUDIT_DLQ;
            message.getMessageProperties().setHeader("x-exception-message", cause.getMessage());
            rabbitTemplate.send(DLX, routingKey, message);
        };
    }

    @Bean
    @ConditionalOnBean(SimpleRabbitListenerContainerFactoryConfigurer.class)
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            MessageRecoverer deadLetterRecoverer) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(RetryInterceptorBuilder.stateless()
                .maxAttempts(3)
                .backOffOptions(1000, 2.0, 10000)
                .recoverer(deadLetterRecoverer)
                .build());
        return factory;
    }
}
