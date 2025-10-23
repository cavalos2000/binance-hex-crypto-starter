package dev.crypto.account.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record AccountBalanceResponse(
    String accountId,
    Instant fetchedAt,
    List<AssetBalanceResponse> balances
) {

  public AccountBalanceResponse {
    Objects.requireNonNull(accountId, "accountId cannot be null");
    Objects.requireNonNull(fetchedAt, "fetchedAt cannot be null");
    Objects.requireNonNull(balances, "balances cannot be null");
    balances = List.copyOf(balances);
  }

  public record AssetBalanceResponse(String asset, BigDecimal free, BigDecimal locked) {
    public AssetBalanceResponse {
      Objects.requireNonNull(asset, "asset cannot be null");
      Objects.requireNonNull(free, "free cannot be null");
      Objects.requireNonNull(locked, "locked cannot be null");
    }
  }
}
