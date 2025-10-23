package dev.crypto.account.domain.event;

import dev.crypto.account.domain.AccountBalanceSnapshot;

import java.time.Instant;
import java.util.Objects;

public record AccountBalanceRefreshedEvent(
    String accountId,
    Instant occurredAt,
    AccountBalanceSnapshot snapshot
) {

  public AccountBalanceRefreshedEvent {
    Objects.requireNonNull(accountId, "accountId cannot be null");
    Objects.requireNonNull(occurredAt, "occurredAt cannot be null");
    Objects.requireNonNull(snapshot, "snapshot cannot be null");
    if (accountId.isBlank()) {
      throw new IllegalArgumentException("accountId cannot be blank");
    }
  }

  public static AccountBalanceRefreshedEvent fromSnapshot(AccountBalanceSnapshot snapshot) {
    return new AccountBalanceRefreshedEvent(snapshot.accountId(), snapshot.fetchedAt(), snapshot);
  }
}
