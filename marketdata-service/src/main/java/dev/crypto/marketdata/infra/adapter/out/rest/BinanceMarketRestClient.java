package dev.crypto.marketdata.infra.adapter.out.rest;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.marketdata.application.port.out.BinanceMarketRestPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class BinanceMarketRestClient implements BinanceMarketRestPort {

  private final WebClient webClient;

  public BinanceMarketRestClient(@Qualifier("binanceWebClient") WebClient webClient) {
    this.webClient = webClient;
  }

  @Override
  public Mono<JsonNode> get(String path, Map<String, Object> queryParams) {
    return webClient.get()
        .uri(uriBuilder -> {
          uriBuilder.path(path);
          queryParams.forEach((key, value) -> {
            if (value != null) {
              uriBuilder.queryParam(key, value);
            }
          });
          return uriBuilder.build();
        })
        .retrieve()
        .bodyToMono(JsonNode.class);
  }
}
