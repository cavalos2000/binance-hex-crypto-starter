package dev.crypto.order.infra.adapter.out.binance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.order.application.port.out.BinanceOrderPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import org.springframework.http.HttpMethod;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

@Component
public class BinanceOrderClient implements BinanceOrderPort {

  private final WebClient signedWebClient;
  private final ObjectMapper objectMapper;

  @Autowired
  public BinanceOrderClient(@Qualifier("binanceSignedWebClient") WebClient signedWebClient,
                            ObjectMapper objectMapper) {
    this.signedWebClient = signedWebClient;
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<JsonNode> testOrder(Map<String, String> params) {
    return exchange(HttpMethod.POST, "/api/v3/order/test", params);
  }

  @Override
  public Mono<JsonNode> placeOrder(Map<String, String> params) {
    return exchange(HttpMethod.POST, "/api/v3/order", params);
  }

  @Override
  public Mono<JsonNode> cancelOrder(Map<String, String> params) {
    return exchange(HttpMethod.DELETE, "/api/v3/order", params);
  }

  @Override
  public Mono<JsonNode> cancelAllOrders(Map<String, String> params) {
    return exchange(HttpMethod.DELETE, "/api/v3/openOrders", params);
  }

  @Override
  public Mono<JsonNode> getOrder(Map<String, String> params) {
    return exchange(HttpMethod.GET, "/api/v3/order", params);
  }

  @Override
  public Mono<JsonNode> getOpenOrders(Map<String, String> params) {
    return exchange(HttpMethod.GET, "/api/v3/openOrders", params);
  }

  @Override
  public Mono<JsonNode> getAllOrders(Map<String, String> params) {
    return exchange(HttpMethod.GET, "/api/v3/allOrders", params);
  }

  private Mono<JsonNode> exchange(HttpMethod method, String path, Map<String, String> params) {
    WebClient.RequestHeadersUriSpec<?> request;
    if (GET.equals(method)) {
      request = signedWebClient.get();
    } else if (POST.equals(method)) {
      request = signedWebClient.post();
    } else if (DELETE.equals(method)) {
      request = signedWebClient.delete();
    } else {
      throw new IllegalArgumentException("Unsupported method: " + method);
    }

    return request.uri(uriBuilder -> {
          uriBuilder.path(path);
          params.forEach((key, value) -> uriBuilder.queryParam(key, value));
          return uriBuilder.build();
        })
        .retrieve()
        .bodyToMono(JsonNode.class)
        .switchIfEmpty(Mono.fromCallable(objectMapper::createObjectNode));
  }
}
