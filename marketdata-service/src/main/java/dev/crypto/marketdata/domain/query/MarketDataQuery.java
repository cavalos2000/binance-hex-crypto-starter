package dev.crypto.marketdata.domain.query;

import java.util.Objects;

public record MarketDataQuery(
    String symbol,
    boolean cachedOnly
) {

  public MarketDataQuery {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    if (symbol.isBlank()) {
      throw new IllegalArgumentException("symbol cannot be blank");
    }
  }
}
