package dev.crypto.marketdata.domain.event;

import dev.crypto.marketdata.domain.TickerSnapshot;

import java.time.Instant;
import java.util.Objects;

public record MarketDataRefreshedEvent(
    String symbol,
    Instant occurredAt,
    TickerSnapshot snapshot
) {

  public MarketDataRefreshedEvent {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(occurredAt, "occurredAt cannot be null");
    Objects.requireNonNull(snapshot, "snapshot cannot be null");
    if (symbol.isBlank()) {
      throw new IllegalArgumentException("symbol cannot be blank");
    }
  }

  public static MarketDataRefreshedEvent fromSnapshot(TickerSnapshot snapshot) {
    return new MarketDataRefreshedEvent(snapshot.symbol(), snapshot.fetchedAt(), snapshot);
  }
}
