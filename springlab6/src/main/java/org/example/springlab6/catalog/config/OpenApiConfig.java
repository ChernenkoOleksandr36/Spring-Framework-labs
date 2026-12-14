package org.example.springlab6.catalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Електронний каталог товарів API")
                        .version("1.0")
                        .description("RESTful вебсервіс для керування категоріями та товарами (Лабораторна робота №6 — Spring Data JPA)"));
    }
}
