package dev.crypto.ai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

  public static final String AI_ASSISTANT_API_GROUP = "ai-assistant-service";

  @Bean
  GroupedOpenApi aiAssistantApi() {
    return GroupedOpenApi.builder()
        .group(AI_ASSISTANT_API_GROUP)
        .pathsToMatch("/ai/**")
        .build();
  }

  @Bean
  OpenAPI aiAssistantOpenAPI() {
    return new OpenAPI()
        .servers(List.of(new Server().url("/")))
        .info(new Info()
            .title("AI Assistant Service API")
            .description("Comandos de asistencia de trading expuestos vía AI Assistant Service.")
            .version("0.1.0")
            .license(new License().name("Apache 2.0")));
  }
}
