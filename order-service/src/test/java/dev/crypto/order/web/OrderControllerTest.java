package dev.crypto.order.web;

import dev.crypto.order.application.port.in.PlaceOrderUseCase;
import dev.crypto.order.domain.Order;
import dev.crypto.order.domain.OrderSide;
import dev.crypto.order.domain.OrderType;
import dev.crypto.order.infra.adapter.in.web.OrderController;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = OrderController.class)
@Import(OrderController.class)
public class OrderControllerTest {

  @Autowired
  WebTestClient client;

  @MockBean
  PlaceOrderUseCase place;

  @Test
  void place_ok() {
    Order input = Order.builder()
        .clientOrderId("cli-1")
        .symbol("BTCUSDT")
        .side(OrderSide.BUY)
        .type(OrderType.MARKET)
        .quantity("0.001")
        .status("NEW")
        .build();
    Mockito.when(place.place(Mockito.any())).thenReturn(Mono.just(input.toBuilder().status("ACK").build()));

    client.post().uri("/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue("{\"symbol\":\"BTCUSDT\",\"side\":\"BUY\",\"type\":\"MARKET\",\"quantity\":\"0.001\"}")
        .exchange()
        .expectStatus().is2xxSuccessful()
        .expectBody()
        .jsonPath("$.status").isEqualTo("ACK")
        .jsonPath("$.symbol").isEqualTo("BTCUSDT");
  }
}
