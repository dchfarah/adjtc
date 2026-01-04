package br.com.fiap.adjtc.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition
public class OpenAPIConfig {

    @Bean
    public OpenAPI adjt10Challenge() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("ADJT Challenge API")
                                .description("ADJT challenge project for specialization course")
                                .version("v0.0.1")
                                .license(
                                        new License()
                                                .name("Apache 2.0")
                                                .url("https://raw.githubusercontent.com/dchfarah/adjtc/master/LICENSE")
                                )
                );
    }
}
