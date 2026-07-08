package com.cph.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 metadata configuration for Swagger UI.
 *
 * <p>Accessible at {@code /swagger-ui.html} (redirects to the UI) and
 * {@code /v3/api-docs} (raw JSON specification).
 */
@Configuration
public class OpenApiConfig {

    /** Provides the global API metadata shown in Swagger UI. */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Competitive Programming Hub API")
                        .description("Aggregates programming contests from multiple "
                                + "competitive programming platforms into a single dashboard.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CPH Team")
                                .email("team@cph.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local dev")));
    }
}
