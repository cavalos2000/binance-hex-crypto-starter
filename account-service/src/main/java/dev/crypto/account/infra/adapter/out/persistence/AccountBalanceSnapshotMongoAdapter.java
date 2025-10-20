package dev.crypto.account.infra.adapter.out.persistence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.account.application.port.out.AccountBalanceSnapshotPort;
import dev.crypto.account.infra.adapter.out.persistence.document.AccountBalanceSnapshotDocument;
import dev.crypto.account.infra.adapter.out.persistence.repository.AccountBalanceSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountBalanceSnapshotMongoAdapter implements AccountBalanceSnapshotPort {

  private static final String SNAPSHOT_ID = "latest";

  private final AccountBalanceSnapshotRepository repository;
  private final ObjectMapper objectMapper;

  @Override
  public Mono<Void> save(JsonNode payload) {
    try {
      String serialized = objectMapper.writeValueAsString(payload);
      AccountBalanceSnapshotDocument document =
          new AccountBalanceSnapshotDocument(SNAPSHOT_ID, Instant.now(), serialized);
      return repository.save(document)
          .doOnSuccess(doc -> log.debug("Stored account snapshot at {}", doc.updatedAt()))
          .then();
    } catch (Exception e) {
      return Mono.error(new IllegalStateException("Failed to serialize account snapshot", e));
    }
  }

  @Override
  public Mono<JsonNode> findLatest() {
    return repository.findById(SNAPSHOT_ID)
        .flatMap(doc -> {
          try {
            return Mono.just(objectMapper.readTree(doc.payload()));
          } catch (Exception e) {
            return Mono.error(new IllegalStateException("Failed to parse stored account snapshot", e));
          }
        });
  }
}
