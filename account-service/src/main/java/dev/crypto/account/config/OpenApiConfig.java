package dev.crypto.account.config;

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

  public static final String ACCOUNT_API_GROUP = "account-service";

  @Bean
  GroupedOpenApi accountApi() {
    return GroupedOpenApi.builder()
        .group(ACCOUNT_API_GROUP)
        .pathsToMatch("/accounts/**")
        .build();
  }

  @Bean
  OpenAPI accountOpenAPI() {
    return new OpenAPI()
        .servers(List.of(new Server().url("/")))
        .info(new Info()
            .title("Account Service API")
            .description("Endpoints para consultar balances y otra información de cuentas en Binance Testnet.")
            .version("0.1.0")
            .license(new License().name("Apache 2.0")));
  }
}
