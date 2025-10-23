package dev.crypto.account.domain.query;

import java.util.Objects;

public record AccountBalancesQuery(
    String accountId,
    boolean cachedOnly
) {

  public AccountBalancesQuery {
    Objects.requireNonNull(accountId, "accountId cannot be null");
    if (accountId.isBlank()) {
      throw new IllegalArgumentException("accountId cannot be blank");
    }
  }
}
