package com.example.secure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 4 auto-configures Jackson 3 ({@code tools.jackson}), but POS/purchase mappers
 * still use the Jackson 2 {@code com.fasterxml.jackson.databind.ObjectMapper} API
 * (also pulled in via jjwt-jackson). Provide an explicit bean for those inject sites.
 */
@Configuration
class JacksonConfig {

    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }
}
