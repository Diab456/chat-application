package com.chatapp.chat_application.infrastructure.config.messaging;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@SuppressWarnings("null")
public class RabbitMQAdvancedConfiguration {
    
    // Exchange names
    public static final String CHAT_EXCHANGE = "chat.exchange";
    public static final String CHAT_DLX_EXCHANGE = "chat.dlx.exchange";
    public static final String RETRY_EXCHANGE = "chat.retry.exchange";
    
    // Queue names - Main
    public static final String MESSAGE_QUEUE = "chat.message.queue";
    public static final String PRESENCE_QUEUE = "chat.presence.queue";
    public static final String TYPING_QUEUE = "chat.typing.queue";
    public static final String NOTIFICATION_QUEUE = "chat.notification.queue";
    
    // Queue names - DLQ
    public static final String MESSAGE_DLQ = "chat.message.dlq";
    public static final String PRESENCE_DLQ = "chat.presence.dlq";
    public static final String TYPING_DLQ = "chat.typing.dlq";
    public static final String NOTIFICATION_DLQ = "chat.notification.dlq";
    
    // Queue names - Retry
    public static final String MESSAGE_RETRY_QUEUE = "chat.message.retry.queue";
    public static final String PRESENCE_RETRY_QUEUE = "chat.presence.retry.queue";
    public static final String NOTIFICATION_RETRY_QUEUE = "chat.notification.retry.queue";
    
    // Routing keys
    public static final String MESSAGE_ROUTING_KEY = "message.#";
    public static final String PRESENCE_ROUTING_KEY = "presence.#";
    public static final String TYPING_ROUTING_KEY = "typing.#";
    public static final String NOTIFICATION_ROUTING_KEY = "notification.#";
    public static final String DLQ_ROUTING_KEY = "dlq";
    
    @Value("${rabbitmq.retry.max-attempts:3}")
    private int maxRetries;
    
    @Value("${rabbitmq.retry.initial-interval:1000}")
    private long initialInterval;
    
    @Value("${rabbitmq.retry.multiplier:2.0}")
    private double multiplier;
    
    @Value("${rabbitmq.retry.max-interval:10000}")
    private long maxInterval;
    
    @Value("${rabbitmq.message.ttl:3600000}")
    private int messageTtl;
    
    @Value("${rabbitmq.retry.delay:5000}")
    private int retryDelay;
    
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
    
    @Bean
    public RetryTemplate retryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();
        
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(maxRetries);
        retryTemplate.setRetryPolicy(retryPolicy);
        
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(initialInterval);
        backOffPolicy.setMultiplier(multiplier);
        backOffPolicy.setMaxInterval(maxInterval);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        
        return retryTemplate;
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            RetryTemplate retryTemplate) {
        
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        template.setRetryTemplate(retryTemplate);
        template.setMandatory(true);
        
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("Message confirmed: {}", correlationData != null ? correlationData.getId() : "unknown");
            } else {
                log.error("Message NOT confirmed: {}, cause: {}", 
                    correlationData != null ? correlationData.getId() : "unknown", cause);
            }
        });
        
        template.setReturnsCallback(returned -> {
            log.error("Message returned - Exchange: {}, RoutingKey: {}, Reply: {}", 
                returned.getExchange(),
                returned.getRoutingKey(),
                returned.getReplyText());
        });
        
        return template;
    }
    
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {
        
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setConcurrentConsumers(5);
        factory.setMaxConcurrentConsumers(10);
        factory.setPrefetchCount(10);
        factory.setDefaultRequeueRejected(false);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        
        return factory;
    }
    
    @Bean
    public TopicExchange chatExchange() {
        return ExchangeBuilder
                .topicExchange(CHAT_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder
                .directExchange(CHAT_DLX_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    public DirectExchange retryExchange() {
        return ExchangeBuilder
                .directExchange(RETRY_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    public Queue messageQueue() {
        return QueueBuilder
                .durable(MESSAGE_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .withArgument("x-message-ttl", messageTtl)
                .build();
    }
    
    @Bean
    public Queue messageDLQ() {
        return QueueBuilder.durable(MESSAGE_DLQ).build();
    }
    
    @Bean
    public Queue messageRetryQueue() {
        return QueueBuilder
                .durable(MESSAGE_RETRY_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "message.retry")
                .withArgument("x-message-ttl", retryDelay)
                .build();
    }
    
    @Bean
    public Binding messageQueueBinding() {
        return BindingBuilder
                .bind(messageQueue())
                .to(chatExchange())
                .with(MESSAGE_ROUTING_KEY);
    }
    
    @Bean
    public Binding messageDLQBinding() {
        return BindingBuilder
                .bind(messageDLQ())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }
    
    @Bean
    public Binding messageRetryBinding() {
        return BindingBuilder
                .bind(messageRetryQueue())
                .to(retryExchange())
                .with("message.retry");
    }
    
    @Bean
    public Queue presenceQueue() {
        return QueueBuilder
                .durable(PRESENCE_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .withArgument("x-message-ttl", 300000)
                .build();
    }
    
    @Bean
    public Queue presenceDLQ() {
        return QueueBuilder.durable(PRESENCE_DLQ).build();
    }
    
    @Bean
    public Queue presenceRetryQueue() {
        return QueueBuilder
                .durable(PRESENCE_RETRY_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "presence.retry")
                .withArgument("x-message-ttl", retryDelay)
                .build();
    }
    
    @Bean
    public Binding presenceQueueBinding() {
        return BindingBuilder
                .bind(presenceQueue())
                .to(chatExchange())
                .with(PRESENCE_ROUTING_KEY);
    }
    
    @Bean
    public Binding presenceDLQBinding() {
        return BindingBuilder
                .bind(presenceDLQ())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }
    
    @Bean
    public Binding presenceRetryBinding() {
        return BindingBuilder
                .bind(presenceRetryQueue())
                .to(retryExchange())
                .with("presence.retry");
    }
    
    @Bean
    public Queue typingQueue() {
        return QueueBuilder
                .durable(TYPING_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .withArgument("x-message-ttl", 10000)
                .build();
    }
    
    @Bean
    public Queue typingDLQ() {
        return QueueBuilder.durable(TYPING_DLQ).build();
    }
    
    @Bean
    public Binding typingQueueBinding() {
        return BindingBuilder
                .bind(typingQueue())
                .to(chatExchange())
                .with(TYPING_ROUTING_KEY);
    }
    
    @Bean
    public Binding typingDLQBinding() {
        return BindingBuilder
                .bind(typingDLQ())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }
    
    @Bean
    public Queue notificationQueue() {
        return QueueBuilder
                .durable(NOTIFICATION_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .withArgument("x-message-ttl", 600000)
                .build();
    }
    
    @Bean
    public Queue notificationDLQ() {
        return QueueBuilder.durable(NOTIFICATION_DLQ).build();
    }
    
    @Bean
    public Queue notificationRetryQueue() {
        return QueueBuilder
                .durable(NOTIFICATION_RETRY_QUEUE)
                .withArgument("x-dead-letter-exchange", CHAT_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "notification.retry")
                .withArgument("x-message-ttl", retryDelay)
                .build();
    }
    
    @Bean
    public Binding notificationQueueBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(chatExchange())
                .with(NOTIFICATION_ROUTING_KEY);
    }
    
    @Bean
    public Binding notificationDLQBinding() {
        return BindingBuilder
                .bind(notificationDLQ())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }
    
    @Bean
    public Binding notificationRetryBinding() {
        return BindingBuilder
                .bind(notificationRetryQueue())
                .to(retryExchange())
                .with("notification.retry");
    }
}