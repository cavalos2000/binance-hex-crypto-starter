package dev.crypto.marketdata.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record MarketDataResponse(
    String symbol,
    Instant fetchedAt,
    BigDecimal lastPrice,
    BigDecimal bidPrice,
    BigDecimal askPrice,
    BigDecimal volume
) {

  public MarketDataResponse {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(fetchedAt, "fetchedAt cannot be null");
    Objects.requireNonNull(lastPrice, "lastPrice cannot be null");
    Objects.requireNonNull(bidPrice, "bidPrice cannot be null");
    Objects.requireNonNull(askPrice, "askPrice cannot be null");
    Objects.requireNonNull(volume, "volume cannot be null");
  }
}
