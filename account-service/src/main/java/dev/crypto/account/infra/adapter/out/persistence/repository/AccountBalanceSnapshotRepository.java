package dev.crypto.account.infra.adapter.out.persistence.repository;

import dev.crypto.account.infra.adapter.out.persistence.document.AccountBalanceSnapshotDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface AccountBalanceSnapshotRepository extends ReactiveMongoRepository<AccountBalanceSnapshotDocument, String> {

  Mono<AccountBalanceSnapshotDocument> findFirstByAccountIdOrderByFetchedAtDesc(String accountId);
}
