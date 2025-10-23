package dev.crypto.account.infra.adapter.out.persistence;

import dev.crypto.account.application.port.out.BalanceSnapshotPort;
import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryBalanceSnapshotAdapter implements BalanceSnapshotPort {

  private final Map<String, AccountBalanceSnapshot> snapshots = new ConcurrentHashMap<>();

  @Override
  public Mono<AccountBalanceSnapshot> save(AccountBalanceSnapshot snapshot) {
    snapshots.put(snapshot.accountId(), snapshot);
    return Mono.just(snapshot);
  }

  @Override
  public Mono<AccountBalanceSnapshot> findLatest(AccountBalancesQuery query) {
    AccountBalanceSnapshot snapshot = snapshots.get(query.accountId());
    return snapshot != null ? Mono.just(snapshot) : Mono.empty();
  }
}
