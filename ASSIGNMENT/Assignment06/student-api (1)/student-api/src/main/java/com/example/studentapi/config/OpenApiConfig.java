package com.example.studentapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentApiDocs() {
        return new OpenAPI().info(new Info()
                .title("Student Records API")
                .version("1.0.0")
                .description("REST API for creating, reading, updating and deleting student records.")
                .contact(new Contact().name("Student API Team")));
    }
}
