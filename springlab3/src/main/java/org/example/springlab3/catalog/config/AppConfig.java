package org.example.springlab3.catalog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class AppConfig {

    @Bean
    @Scope("singleton") // за замовчуванням singleton, вказано явно для демонстрації
    public PriceFormatter priceFormatter() {
        return new PriceFormatter("грн");
    }

    @Bean
    @Scope("prototype") // новий екземпляр при кожному зверненні
    public OperationTrace operationTrace() {
        return new OperationTrace();
    }
}
