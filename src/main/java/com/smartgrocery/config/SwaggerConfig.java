package com.smartgrocery.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI smartGroceryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Grocery Management System API")
                        .description("A comprehensive platform for managing grocery operations " +
                                "including suppliers, inventory, orders, delivery, and customers.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Arul")
                                .email("arul@smartgrocery.com")
                                .url("https://smartgrocery.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                // Global security requirement - Basic Auth applied to all endpoints
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH, new SecurityScheme()
                                .name(BASIC_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Enter your registered email and password")));
    }
}
