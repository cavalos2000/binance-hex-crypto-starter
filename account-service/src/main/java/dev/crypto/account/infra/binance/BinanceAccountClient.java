package dev.crypto.account.infra.binance;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.account.application.port.out.BinanceAccountPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Slf4j
@Component
public class BinanceAccountClient implements BinanceAccountPort {

  private static final String CIRCUIT_NAME = "binanceAccount";

  private final WebClient binanceSignedWebClient;

  public BinanceAccountClient(@Qualifier("binanceSignedWebClient") WebClient binanceSignedWebClient) {
    this.binanceSignedWebClient = binanceSignedWebClient;
  }

  @Override
  @CircuitBreaker(name = CIRCUIT_NAME, fallbackMethod = "fallbackBalances")
  public Mono<JsonNode> fetchBalances() {
    return binanceSignedWebClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v3/account")
            .build())
        .retrieve()
        .bodyToMono(JsonNode.class)
        .retryWhen(Retry.backoff(1, Duration.ofMillis(200))
            .filter(throwable -> !(throwable instanceof IllegalStateException)));
  }

  @SuppressWarnings("unused")
  private Mono<JsonNode> fallbackBalances(Throwable cause) {
    Throwable root = cause != null ? cause : new IllegalStateException("Binance balances unavailable");
    log.warn("Binance account API failed, will attempt to return cached snapshot: {}", root.getMessage());
    return Mono.error(root);
  }
}
