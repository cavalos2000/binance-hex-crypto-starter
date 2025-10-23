package dev.crypto.order.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

public final class SymbolRules {

  private final int basePrecision;
  private final int quotePrecision;
  private final int pricePrecision;
  private final BigDecimal minBaseQuantity;
  private final BigDecimal minQuoteQuantity;
  private final BigDecimal minNotional;

  SymbolRules(int basePrecision,
              int quotePrecision,
              int pricePrecision,
              BigDecimal minBaseQuantity,
              BigDecimal minQuoteQuantity,
              BigDecimal minNotional) {
    this.basePrecision = basePrecision;
    this.quotePrecision = quotePrecision;
    this.pricePrecision = pricePrecision;
    this.minBaseQuantity = minBaseQuantity;
    this.minQuoteQuantity = minQuoteQuantity;
    this.minNotional = minNotional;
  }

  public void validate(OrderType type,
                       OrderSize size,
                       Optional<Price> limitPrice,
                       Optional<Price> stopPrice) {
    Objects.requireNonNull(type, "type cannot be null");
    Objects.requireNonNull(size, "size cannot be null");
    Objects.requireNonNull(limitPrice, "limitPrice cannot be null");
    Objects.requireNonNull(stopPrice, "stopPrice cannot be null");

    if (size.type() == OrderSizeType.BASE) {
      ensureScale(size.fractionDigits(), basePrecision, "quantity");
      ensureMinimum(size.amount(), minBaseQuantity, "quantity");
    } else {
      ensureScale(size.fractionDigits(), quotePrecision, "quoteOrderQty");
      ensureMinimum(size.amount(), minQuoteQuantity, "quoteOrderQty");
    }

    limitPrice.ifPresent(price -> {
      validatePrice(price, "price");
      if (size.type() == OrderSizeType.BASE) {
        ensureMinNotional(price.value().multiply(size.amount()));
      }
    });
    stopPrice.ifPresent(price -> validatePrice(price, "stopPrice"));

    if (type == OrderType.LIMIT && limitPrice.isEmpty()) {
      throw new IllegalArgumentException("LIMIT orders require price");
    }
  }

  private void validatePrice(Price price, String field) {
    ensureScale(price.fractionDigits(), pricePrecision, field);
    ensurePositive(price.value(), field);
  }

  private void ensureScale(int actualScale, int allowedScale, String field) {
    if (allowedScale >= 0 && actualScale > allowedScale) {
      throw new IllegalArgumentException(field + " exceeds allowed precision (" + allowedScale + " decimals)");
    }
  }

  private void ensureMinimum(BigDecimal value, BigDecimal minimum, String field) {
    if (minimum != null && minimum.signum() > 0 && value.compareTo(minimum) < 0) {
      throw new IllegalArgumentException(field + " must be >= " + minimum);
    }
  }

  private void ensureMinNotional(BigDecimal notional) {
    ensureMinimum(notional, minNotional, "notional");
  }

  private void ensurePositive(BigDecimal value, String field) {
    if (value.signum() <= 0) {
      throw new IllegalArgumentException(field + " must be positive");
    }
  }

  static SymbolRules of(int basePrecision,
                        int quotePrecision,
                        int pricePrecision,
                        BigDecimal minBaseQuantity,
                        BigDecimal minQuoteQuantity,
                        BigDecimal minNotional) {
    return new SymbolRules(basePrecision, quotePrecision, pricePrecision,
        minBaseQuantity, minQuoteQuantity, minNotional);
  }
}
