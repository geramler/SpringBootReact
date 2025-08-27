package dev.farhan.movies.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI moviesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movies API")
                        .description("API for managing movies")
                        .version("v1")
                        .contact(new Contact().name("Movies Team"))
                        .license(new License().name("Apache 2.0")));
    }
}