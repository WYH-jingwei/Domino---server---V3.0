package com.domino.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("rabbitmq")
public class RabbitMQConfig {

    public static final String PHONETIC_QUERY_QUEUE = "phonetic.query.queue";
    public static final String PHONETIC_QUERY_EXCHANGE = "phonetic.query.exchange";
    public static final String PHONETIC_QUERY_ROUTING_KEY = "phonetic.query.#";

    public static final String PRONUNCIATION_QUEUE = "pronunciation.queue";
    public static final String PRONUNCIATION_EXCHANGE = "pronunciation.exchange";
    public static final String PRONUNCIATION_ROUTING_KEY = "pronunciation.#";

    public static final String VIDEO_GENERATION_QUEUE = "video.generation.queue";
    public static final String VIDEO_GENERATION_EXCHANGE = "video.generation.exchange";
    public static final String VIDEO_GENERATION_ROUTING_KEY = "video.generation.#";

    public static final String SRS_QUEUE = "srs.queue";
    public static final String SRS_EXCHANGE = "srs.exchange";
    public static final String SRS_ROUTING_KEY = "srs.#";

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        factory.setPrefetchCount(10);
        return factory;
    }

    @Bean
    public Queue phoneticQueryQueue() {
        return new Queue(PHONETIC_QUERY_QUEUE, true, false, false);
    }

    @Bean
    public DirectExchange phoneticQueryExchange() {
        return new DirectExchange(PHONETIC_QUERY_EXCHANGE, true, false);
    }

    @Bean
    public Binding phoneticQueryBinding() {
        return BindingBuilder.bind(phoneticQueryQueue()).to(phoneticQueryExchange()).with(PHONETIC_QUERY_ROUTING_KEY);
    }

    @Bean
    public Queue pronunciationQueue() {
        return new Queue(PRONUNCIATION_QUEUE, true, false, false);
    }

    @Bean
    public DirectExchange pronunciationExchange() {
        return new DirectExchange(PRONUNCIATION_EXCHANGE, true, false);
    }

    @Bean
    public Binding pronunciationBinding() {
        return BindingBuilder.bind(pronunciationQueue()).to(pronunciationExchange()).with(PRONUNCIATION_ROUTING_KEY);
    }

    @Bean
    public Queue videoGenerationQueue() {
        return new Queue(VIDEO_GENERATION_QUEUE, true, false, false);
    }

    @Bean
    public DirectExchange videoGenerationExchange() {
        return new DirectExchange(VIDEO_GENERATION_EXCHANGE, true, false);
    }

    @Bean
    public Binding videoGenerationBinding() {
        return BindingBuilder.bind(videoGenerationQueue()).to(videoGenerationExchange()).with(VIDEO_GENERATION_ROUTING_KEY);
    }

    @Bean
    public Queue srsQueue() {
        return new Queue(SRS_QUEUE, true, false, false);
    }

    @Bean
    public DirectExchange srsExchange() {
        return new DirectExchange(SRS_EXCHANGE, true, false);
    }

    @Bean
    public Binding srsBinding() {
        return BindingBuilder.bind(srsQueue()).to(srsExchange()).with(SRS_ROUTING_KEY);
    }
}