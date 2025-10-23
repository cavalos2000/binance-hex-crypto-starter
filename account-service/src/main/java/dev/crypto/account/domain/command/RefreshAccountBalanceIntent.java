package dev.crypto.account.domain.command;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record RefreshAccountBalanceIntent(
    String accountId,
    boolean forceRefresh,
    Optional<Duration> ttl
) {

  public RefreshAccountBalanceIntent {
    Objects.requireNonNull(accountId, "accountId cannot be null");
    Objects.requireNonNull(ttl, "ttl cannot be null");
    if (accountId.isBlank()) {
      throw new IllegalArgumentException("accountId cannot be blank");
    }
    ttl.ifPresent(duration -> {
      if (duration.isZero() || duration.isNegative()) {
        throw new IllegalArgumentException("ttl must be positive");
      }
    });
  }
}
