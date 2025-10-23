package dev.crypto.marketdata.domain.command;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record RefreshMarketDataCommand(
    String symbol,
    boolean forceRefresh,
    Optional<Duration> ttl
) {

  public RefreshMarketDataCommand {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(ttl, "ttl cannot be null");
    if (symbol.isBlank()) {
      throw new IllegalArgumentException("symbol cannot be blank");
    }
    ttl.ifPresent(duration -> {
      if (duration.isZero() || duration.isNegative()) {
        throw new IllegalArgumentException("ttl must be positive");
      }
    });
  }
}
