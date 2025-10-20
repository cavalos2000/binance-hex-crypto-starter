package dev.crypto.marketdata.application.port.out;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface BinanceMarketRestPort {
  Mono<JsonNode> get(String path, Map<String, Object> queryParams);
}
