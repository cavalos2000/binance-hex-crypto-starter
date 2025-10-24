package dev.crypto.account.infra.adapter.out.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.account.application.port.out.AccountEventPublisher;
import dev.crypto.account.domain.event.AccountBalanceRefreshedEvent;
import dev.crypto.account.infra.adapter.out.event.document.AccountOutboxDocument;
import dev.crypto.account.infra.adapter.out.event.repository.AccountOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class MongoAccountEventPublisher implements AccountEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(MongoAccountEventPublisher.class);

  private final AccountOutboxRepository repository;
  private final ObjectMapper objectMapper;

  public MongoAccountEventPublisher(AccountOutboxRepository repository, ObjectMapper objectMapper) {
    this.repository = repository;
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<Void> publish(AccountBalanceRefreshedEvent event) {
    return Mono.fromCallable(() -> serializePayload(event))
        .flatMap(payload -> repository.save(new AccountOutboxDocument(
            null,
            event.getClass().getSimpleName(),
            event.accountId(),
            event.occurredAt(),
            payload
        )))
        .doOnError(ex -> log.error("Failed to persist outbox event for {}", event.accountId(), ex))
        .then();
  }

  private String serializePayload(AccountBalanceRefreshedEvent event) {
    try {
      return objectMapper.writeValueAsString(event.snapshot());
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Unable to serialize account balance snapshot", e);
    }
  }
}
