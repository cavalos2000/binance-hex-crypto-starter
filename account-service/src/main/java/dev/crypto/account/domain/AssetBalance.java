package dev.crypto.account.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record AssetBalance(String asset, BigDecimal free, BigDecimal locked) {

  public AssetBalance {
    Objects.requireNonNull(asset, "asset cannot be null");
    Objects.requireNonNull(free, "free cannot be null");
    Objects.requireNonNull(locked, "locked cannot be null");
    if (asset.isBlank()) {
      throw new IllegalArgumentException("asset cannot be blank");
    }
    if (free.signum() < 0 || locked.signum() < 0) {
      throw new IllegalArgumentException("balances must be non-negative");
    }
  }
}
