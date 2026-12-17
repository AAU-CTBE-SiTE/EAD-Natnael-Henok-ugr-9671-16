package com.craft.OrderService.config;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The handout says "httptrace must be enabled" to see request traces in Spring Boot Admin.
 * In Spring Boot 3 that feature is called "httpexchanges" and it only works when this bean exists.
 * It keeps the last 100 requests in memory so the Admin UI can show them.
 */
@Configuration
public class ActuatorConfig {

    @Bean
    public HttpExchangeRepository httpExchangeRepository() {
        return new InMemoryHttpExchangeRepository();
    }
}
