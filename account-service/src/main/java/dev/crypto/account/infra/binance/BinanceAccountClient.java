package dev.crypto.account.infra.binance;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.account.application.port.out.BinanceAccountPort;
import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.AssetBalance;
import dev.crypto.account.domain.command.RefreshAccountBalanceCommand;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.StreamSupport;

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
  public Mono<AccountBalanceSnapshot> fetchBalances(RefreshAccountBalanceCommand command) {
    return binanceSignedWebClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v3/account")
            .build())
        .retrieve()
        .bodyToMono(JsonNode.class)
        .retryWhen(Retry.backoff(1, Duration.ofMillis(200))
            .filter(throwable -> !(throwable instanceof IllegalStateException)))
        .map(body -> mapSnapshot(command.accountId(), body));
  }

  @SuppressWarnings("unused")
  private Mono<AccountBalanceSnapshot> fallbackBalances(RefreshAccountBalanceCommand command, Throwable cause) {
    Throwable root = cause != null ? cause : new IllegalStateException("Binance balances unavailable");
    log.warn("Binance account API failed, will attempt to return cached snapshot: {}", root.getMessage());
    return Mono.error(root);
  }

  private AccountBalanceSnapshot mapSnapshot(String accountId, JsonNode body) {
    JsonNode balancesNode = body.path("balances");
    List<AssetBalance> balances;
    if (balancesNode.isArray()) {
      balances = iterateBalances(balancesNode);
    } else {
      balances = List.of();
    }
    return new AccountBalanceSnapshot(accountId, Instant.now(), balances);
  }

  private List<AssetBalance> iterateBalances(JsonNode balancesNode) {
    return StreamSupport.stream(balancesNode.spliterator(), false)
        .map(node -> new AssetBalance(
            node.path("asset").asText(),
            new BigDecimal(node.path("free").asText("0")),
            new BigDecimal(node.path("locked").asText("0"))
        ))
        .toList();
  }
}
