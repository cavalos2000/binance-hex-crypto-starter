package dev.crypto.marketdata.infra.adapter.out.exchange;

import dev.crypto.marketdata.application.port.out.BinanceMarketDataPort;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataCommand;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class BinanceMarketDataClient implements BinanceMarketDataPort {

  private static final String CIRCUIT_NAME = "binanceMarketData";
  private static final String RATE_LIMITER = "binanceMarketDataLimiter";

  private final @Qualifier("binanceWebClient") WebClient unsignedWebClient;

  @Override
  @CircuitBreaker(name = CIRCUIT_NAME, fallbackMethod = "fallbackTicker")
  @RateLimiter(name = RATE_LIMITER)
  public Mono<TickerSnapshot> fetchTicker(RefreshMarketDataCommand command) {
    String symbol = normalizeSymbol(command.symbol());
    return unsignedWebClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v3/ticker/24hr")
            .queryParam("symbol", symbol)
            .build())
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(BinanceTickerResponse.class)
        .retryWhen(Retry.backoff(1, Duration.ofMillis(200)))
        .map(response -> response.toDomain(symbol))
        .doOnError(error -> log.warn("Failed to fetch Binance ticker for {}", symbol, error));
  }

  @SuppressWarnings("unused")
  private Mono<TickerSnapshot> fallbackTicker(RefreshMarketDataCommand command, Throwable cause) {
    return Mono.error(new IllegalStateException("Binance market data unavailable for " + command.symbol(), cause));
  }

  private String normalizeSymbol(String symbol) {
    if (!StringUtils.hasText(symbol)) {
      throw new IllegalArgumentException("symbol is required");
    }
    return symbol.replace("/", "").replace("-", "").toUpperCase();
  }

  private record BinanceTickerResponse(String lastPrice,
                                       String bidPrice,
                                       String askPrice,
                                       String volume,
                                       Long closeTime) {

    TickerSnapshot toDomain(String symbol) {
      Instant timestamp = closeTime != null ? Instant.ofEpochMilli(closeTime) : Instant.now();
      return new TickerSnapshot(
          symbol,
          timestamp,
          new BigDecimal(lastPrice),
          new BigDecimal(bidPrice),
          new BigDecimal(askPrice),
          new BigDecimal(volume)
      );
    }
  }
}
