package dev.crypto.order.infra.adapter.out.exchange;

import dev.crypto.order.application.port.out.PlaceOnExchange;
import dev.crypto.order.domain.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class BinanceSpotClient implements PlaceOnExchange {

  @Qualifier("binanceSignedWebClient")
  private final WebClient signedWebClient;

  @Autowired
  public BinanceSpotClient(@Qualifier("binanceSignedWebClient") WebClient signedWebClient) {
    this.signedWebClient = signedWebClient;
  }

  @Override
  public Mono<Order> place(Order order) {
    MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
    params.add("symbol", order.getSymbol());
    params.add("side", order.getSide().name());
    params.add("type", order.getType().name());
    params.add("quantity", order.getQuantity());
    if (order.getPrice()!=null && !order.getPrice().isBlank()) params.add("price", order.getPrice());
    params.add("newClientOrderId", order.getClientOrderId());
    params.add("timestamp", String.valueOf(System.currentTimeMillis()));

    return signedWebClient.post()
        .uri(uriBuilder -> {
          uriBuilder.path("/api/v3/order");
          params.forEach((key, values) -> values.forEach(value -> uriBuilder.queryParam(key, value)));
          return uriBuilder.build();
        })
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(String.class)
        .map(body -> order.toBuilder().status("ACK").build());
  }
}
