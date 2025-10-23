package dev.crypto.marketdata.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record TickerSnapshot(
    String symbol,
    Instant fetchedAt,
    BigDecimal lastPrice,
    BigDecimal bidPrice,
    BigDecimal askPrice,
    BigDecimal volume
) {

  public TickerSnapshot {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(fetchedAt, "fetchedAt cannot be null");
    Objects.requireNonNull(lastPrice, "lastPrice cannot be null");
    Objects.requireNonNull(bidPrice, "bidPrice cannot be null");
    Objects.requireNonNull(askPrice, "askPrice cannot be null");
    Objects.requireNonNull(volume, "volume cannot be null");
    if (symbol.isBlank()) {
      throw new IllegalArgumentException("symbol cannot be blank");
    }
  }
}
