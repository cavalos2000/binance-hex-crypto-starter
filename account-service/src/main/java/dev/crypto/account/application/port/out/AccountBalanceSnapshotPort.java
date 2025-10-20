package dev.crypto.account.application.port.out;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

public interface AccountBalanceSnapshotPort {
  Mono<Void> save(JsonNode payload);
  Mono<JsonNode> findLatest();
}
