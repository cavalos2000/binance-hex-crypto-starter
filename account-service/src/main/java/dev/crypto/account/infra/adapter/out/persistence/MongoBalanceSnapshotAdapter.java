package dev.crypto.account.infra.adapter.out.persistence;

import dev.crypto.account.application.port.out.BalanceSnapshotPort;
import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import dev.crypto.account.infra.adapter.out.persistence.document.AccountBalanceSnapshotDocument;
import dev.crypto.account.infra.adapter.out.persistence.repository.AccountBalanceSnapshotRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class MongoBalanceSnapshotAdapter implements BalanceSnapshotPort {

  private final AccountBalanceSnapshotRepository repository;

  public MongoBalanceSnapshotAdapter(AccountBalanceSnapshotRepository repository) {
    this.repository = repository;
  }

  @Override
  public Mono<AccountBalanceSnapshot> save(AccountBalanceSnapshot snapshot) {
    return repository.save(AccountBalanceSnapshotDocument.fromDomain(snapshot))
        .map(AccountBalanceSnapshotDocument::toDomain);
  }

  @Override
  public Mono<AccountBalanceSnapshot> findLatest(AccountBalancesQuery query) {
    return repository.findFirstByAccountIdOrderByFetchedAtDesc(query.accountId())
        .map(AccountBalanceSnapshotDocument::toDomain);
  }
}
