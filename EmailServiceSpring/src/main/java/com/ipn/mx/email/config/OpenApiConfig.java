package com.ipn.mx.email.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI emailServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Envío de Correos Electrónicos - ESCOM")
                        .version("1.0.0")
                        .description("API REST en Spring Boot 4.x para el envío de correos electrónicos con archivos adjuntos obligatorios mediante Gmail SMTP, JavaMailSender y MimeMessageHelper.")
                        .contact(new Contact()
                                .name("Anthony Gael Acevedo Cardenas")
                                .email("anthonyacevedo092@gmail.com")));
    }
}
