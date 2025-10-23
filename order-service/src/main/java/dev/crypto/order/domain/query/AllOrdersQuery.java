package dev.crypto.order.domain.query;

import dev.crypto.order.domain.Symbol;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public record AllOrdersQuery(
    Symbol symbol,
    Optional<Long> orderId,
    Optional<Instant> startTime,
    Optional<Instant> endTime,
    Optional<Integer> limit,
    Optional<Duration> recvWindow
) {

  public AllOrdersQuery {
    Objects.requireNonNull(symbol, "symbol is required");
    Objects.requireNonNull(orderId, "orderId cannot be null");
    Objects.requireNonNull(startTime, "startTime cannot be null");
    Objects.requireNonNull(endTime, "endTime cannot be null");
    Objects.requireNonNull(limit, "limit cannot be null");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");

    limit.ifPresent(value -> {
      if (value <= 0) {
        throw new IllegalArgumentException("limit must be positive");
      }
    });

    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });

    if (startTime.isPresent() && endTime.isPresent() && startTime.get().isAfter(endTime.get())) {
      throw new IllegalArgumentException("startTime must be <= endTime");
    }
  }
}
