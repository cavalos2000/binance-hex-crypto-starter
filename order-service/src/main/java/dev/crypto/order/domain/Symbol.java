package dev.crypto.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Represents a trading symbol (e.g., BTCUSDT) enforcing the exchange naming contract.
 */
public final class Symbol {

  private static final Pattern PATTERN = Pattern.compile("^[A-Z0-9]{2,20}$");

  private final String value;

  private Symbol(String value) {
    this.value = value;
  }

  public static Symbol of(String raw) {
    Objects.requireNonNull(raw, "symbol cannot be null");
    String normalized = raw.trim().toUpperCase();
    if (!PATTERN.matcher(normalized).matches()) {
      throw new IllegalArgumentException("Invalid symbol format: " + raw);
    }
    return new Symbol(normalized);
  }

  public String value() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    return this == obj || (obj instanceof Symbol other && value.equals(other.value));
  }
}
