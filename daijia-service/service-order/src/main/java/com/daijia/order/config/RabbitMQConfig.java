package com.daijia.order.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 队列/交换机配置
 */
@Configuration
public class RabbitMQConfig {

    // === 订单调度队列 ===
    @Bean
    public DirectExchange orderExchange() {
        return ExchangeBuilder.directExchange("daijia.order.exchange")
                .durable(true).build();
    }

    @Bean
    public Queue orderDispatchQueue() {
        return QueueBuilder.durable("daijia.order.dispatch.queue")
                .withArgument("x-dead-letter-exchange", "daijia.order.dlx")
                .withArgument("x-dead-letter-routing-key", "order.dispatch.dead")
                .build();
    }

    @Bean
    public Binding orderDispatchBinding() {
        return BindingBuilder.bind(orderDispatchQueue())
                .to(orderExchange())
                .with("order.dispatch");
    }

    // === 司机通知队列 ===
    @Bean
    public Queue orderAcceptedQueue() {
        return QueueBuilder.durable("daijia.order.accepted.queue").build();
    }

    @Bean
    public Binding orderAcceptedBinding() {
        return BindingBuilder.bind(orderAcceptedQueue())
                .to(orderExchange())
                .with("order.accepted");
    }

    // === 订单结束队列 ===
    @Bean
    public Queue orderFinishedQueue() {
        return QueueBuilder.durable("daijia.order.finished.queue").build();
    }

    @Bean
    public Binding orderFinishedBinding() {
        return BindingBuilder.bind(orderFinishedQueue())
                .to(orderExchange())
                .with("order.finished");
    }

    // === 死信队列（处理超时取消） ===
    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder.directExchange("daijia.order.dlx")
                .durable(true).build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable("daijia.order.dispatch.dead.queue").build();
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with("order.dispatch.dead");
    }
}
