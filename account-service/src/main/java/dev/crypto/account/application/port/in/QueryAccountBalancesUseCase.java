package dev.crypto.account.application.port.in;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

public interface QueryAccountBalancesUseCase {
  Mono<JsonNode> handle();
}
