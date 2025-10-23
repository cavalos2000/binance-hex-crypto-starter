package dev.crypto.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Represents a limit or stop price with exchange formatting.
 */
public final class Price {

  private final BigDecimal value;

  private Price(BigDecimal value) {
    this.value = value;
  }

  public static Price of(BigDecimal value) {
    Objects.requireNonNull(value, "price cannot be null");
    if (value.signum() <= 0) {
      throw new IllegalArgumentException("price must be positive");
    }
    return new Price(value.setScale(16, RoundingMode.HALF_UP));
  }

  public BigDecimal value() {
    return value;
  }

  public String toExchangeString() {
    return value.stripTrailingZeros().toPlainString();
  }

  @Override
  public String toString() {
    return value.toPlainString();
  }
}
