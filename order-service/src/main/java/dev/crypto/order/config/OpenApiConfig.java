package dev.crypto.order.config;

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

  public static final String ORDER_API_GROUP = "order-service";

  @Bean
  GroupedOpenApi orderApi() {
    return GroupedOpenApi.builder()
        .group(ORDER_API_GROUP)
        .pathsToMatch("/orders/**")
        .build();
  }

  @Bean
  OpenAPI orderOpenAPI() {
    return new OpenAPI()
        .servers(List.of(new Server().url("/")))
        .info(new Info()
            .title("Order Service API")
            .description("Endpoints para enrutar órdenes Spot a Binance Testnet.")
            .version("0.1.0")
            .license(new License().name("Apache 2.0")));
  }
}
