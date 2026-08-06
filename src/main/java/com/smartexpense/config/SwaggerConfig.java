package com.smartexpense.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Expense Tracker API")
                        .version("1.0.0")
                        .description("A comprehensive API for tracking personal expenses, managing budgets, and generating financial reports.")
                        .contact(new Contact()
                                .name("Smart Expense Tracker Team")
                                .email("support@smartexpense.com")
                                .url("https://smartexpense.com")));
    }
}
