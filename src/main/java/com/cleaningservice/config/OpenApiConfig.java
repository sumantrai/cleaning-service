package com.cleaningservice.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cleaningServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Cleaning Service Booking API")
                .version("1.0.0")
                .description("""
                    ## Cleaning Service Booking System
                    
                    Manages cleaning appointments with 25 professionals across 5 vehicles.
                    
                    ### Business Rules
                    - **Working hours**: 08:00 – 22:00
                    - **Working days**: Monday – Thursday, Saturday – Sunday (no Fridays)
                    - **Duration**: 2 or 4 hours only
                    - **Cleaners per booking**: 1 – 3
                    - **Multi-cleaner bookings**: All cleaners must be from the same vehicle
                    - **Break time**: 30 minutes mandatory between consecutive bookings per cleaner
                    """)
                .contact(new Contact()
                    .name("CleanPro Engineering")
                    .email("api@cleanpro.com"))
                .license(new License().name("Proprietary")))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Local Development"),
                new Server().url("https://api.cleanpro.com").description("Production")))
            .externalDocs(new ExternalDocumentation()
                .description("Full Documentation")
                .url("https://docs.cleanpro.com"));
    }
}
