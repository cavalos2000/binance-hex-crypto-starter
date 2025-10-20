package dev.crypto.marketdata.config;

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

  public static final String MARKETDATA_GROUP = "marketdata-service";

  @Bean
  GroupedOpenApi marketdataApi() {
    return GroupedOpenApi.builder()
        .group(MARKETDATA_GROUP)
        .pathsToMatch("/md/**")
        .build();
  }

  @Bean
  OpenAPI marketdataOpenAPI() {
    return new OpenAPI()
        .servers(List.of(new Server().url("/")))
        .info(new Info()
            .title("Market Data Service API")
            .description("Endpoints públicos de Binance Spot para datos de mercado (REST + streams).")
            .version("0.1.0")
            .license(new License().name("Apache 2.0")));
  }
}
