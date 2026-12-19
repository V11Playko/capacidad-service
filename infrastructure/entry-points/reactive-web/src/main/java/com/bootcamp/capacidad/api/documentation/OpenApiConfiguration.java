package com.bootcamp.capacidad.api.documentation;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Capacidad Service")
                .description("Microservicio que administra las capacidades del bootcamp")
                .version("1.0.0"));
    }
}
