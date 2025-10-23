package dev.crypto.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Quantifies an order either in base asset units or quote asset notional.
 */
public final class OrderSize {

  private final BigDecimal amount;
  private final OrderSizeType type;

  private OrderSize(BigDecimal amount, OrderSizeType type) {
    this.amount = amount;
    this.type = type;
  }

  public static OrderSize base(BigDecimal amount) {
    return new OrderSize(validate(amount, "quantity"), OrderSizeType.BASE);
  }

  public static OrderSize quote(BigDecimal amount) {
    return new OrderSize(validate(amount, "quoteOrderQty"), OrderSizeType.QUOTE);
  }

  public BigDecimal amount() {
    return amount;
  }

  public OrderSizeType type() {
    return type;
  }

  public String toExchangeString() {
    return amount.stripTrailingZeros().toPlainString();
  }

  public int fractionDigits() {
    BigDecimal normalized = amount.stripTrailingZeros();
    return normalized.scale() < 0 ? 0 : normalized.scale();
  }

  private static BigDecimal validate(BigDecimal value, String field) {
    Objects.requireNonNull(value, field + " cannot be null");
    if (value.signum() <= 0) {
      throw new IllegalArgumentException(field + " must be positive");
    }
    BigDecimal normalized = value.stripTrailingZeros();
    if (normalized.scale() < 0) {
      normalized = normalized.setScale(0, RoundingMode.UNNECESSARY);
    }
    return normalized;
  }
}
