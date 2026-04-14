package com.micro.teammanagement.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "entreprise.exchange";
    public static final String TEAM_QUEUE_NAME = "team.entreprise.created.queue";
    public static final String ROUTING_KEY = "entreprise.created";

    @Bean
    public TopicExchange entrepriseExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue teamQueue() {
        return new Queue(TEAM_QUEUE_NAME);
    }

    @Bean
    public Binding bindingTeam(Queue teamQueue, TopicExchange entrepriseExchange) {
        return BindingBuilder.bind(teamQueue).to(entrepriseExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
