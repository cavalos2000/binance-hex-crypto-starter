package dev.crypto.account.infra.adapter.out.event.repository;

import dev.crypto.account.infra.adapter.out.event.document.AccountOutboxDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface AccountOutboxRepository extends ReactiveMongoRepository<AccountOutboxDocument, String> {
}
