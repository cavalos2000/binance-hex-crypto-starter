package dev.crypto.account.application.port.out;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

public interface BinanceAccountPort {
  Mono<JsonNode> fetchBalances();
}
