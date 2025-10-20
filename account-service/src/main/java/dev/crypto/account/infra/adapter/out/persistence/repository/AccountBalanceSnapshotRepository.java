package dev.crypto.account.infra.adapter.out.persistence.repository;

import dev.crypto.account.infra.adapter.out.persistence.document.AccountBalanceSnapshotDocument;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface AccountBalanceSnapshotRepository extends ReactiveCrudRepository<AccountBalanceSnapshotDocument, String> {
}
