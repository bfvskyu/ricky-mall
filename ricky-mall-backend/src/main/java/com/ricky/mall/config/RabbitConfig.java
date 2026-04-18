package com.ricky.mall.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {
    @Bean
    public Queue dlxQueue() {
        return new Queue("mall.order.dlx.queue", true);
    }
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange("mall.order.dlx.exchange");
    }
    @Bean
    public Binding dlxBinding() {
        return BindingBuilder.bind(dlxQueue()).to(dlxExchange()).with("mall.order.dlx.routing");
    }
    @Bean
    public Queue waitQueue() {
        Map<String,Object> args = new HashMap<>();
        args.put("x-message-ttl",10 * 1000);
        args.put("x-dead-letter-exchange", "mall.order.dlx.exchange");
        args.put("x-dead-letter-routing-key", "mall.order.dlx.routing");
        return new Queue("mall.order.wait.queue2",true,false,false,args);
    }
}
