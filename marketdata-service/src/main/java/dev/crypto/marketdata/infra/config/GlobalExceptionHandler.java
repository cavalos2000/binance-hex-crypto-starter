package dev.crypto.marketdata.infra.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {

  @Override
  public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
    if (ex instanceof WebClientResponseException clientError) {
      return writeError(exchange, clientError.getStatusCode(), "BINANCE_ERROR", clientError.getResponseBodyAsString(StandardCharsets.UTF_8));
    }
    if (ex instanceof ResponseStatusException statusException) {
      return writeError(exchange, statusException.getStatusCode(), "APPLICATION_ERROR", statusException.getReason());
    }
    log.error("Unexpected error", ex);
    return writeError(exchange, HttpStatus.INTERNAL_SERVER_ERROR, "APPLICATION_ERROR", ex.getMessage());
  }

  private Mono<Void> writeError(ServerWebExchange exchange, HttpStatusCode status, String type, String detail) {
    exchange.getResponse().setStatusCode(status);
    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
    int statusValue = status.value();
    String payload = String.format("{\"type\":\"%s\",\"status\":%d,\"detail\":%s}",
        type,
        statusValue,
        format(detail));
    byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
    return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
  }

  private String format(String detail) {
    if (detail == null || detail.isBlank()) {
      return "\"\"";
    }
    return "\"" + detail.replace("\"", "\\\"") + "\"";
  }
}
