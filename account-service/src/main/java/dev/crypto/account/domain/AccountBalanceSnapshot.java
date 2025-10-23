package dev.crypto.account.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record AccountBalanceSnapshot(
    String accountId,
    Instant fetchedAt,
    List<AssetBalance> balances
) {

  public AccountBalanceSnapshot {
    Objects.requireNonNull(accountId, "accountId cannot be null");
    Objects.requireNonNull(fetchedAt, "fetchedAt cannot be null");
    Objects.requireNonNull(balances, "balances cannot be null");

    if (accountId.isBlank()) {
      throw new IllegalArgumentException("accountId cannot be blank");
    }

    balances = List.copyOf(balances);
  }
}
