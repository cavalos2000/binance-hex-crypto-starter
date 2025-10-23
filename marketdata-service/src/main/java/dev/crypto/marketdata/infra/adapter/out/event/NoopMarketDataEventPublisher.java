package dev.crypto.marketdata.infra.adapter.out.event;

import dev.crypto.marketdata.application.port.out.MarketDataEventPublisher;
import dev.crypto.marketdata.domain.event.MarketDataRefreshedEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class NoopMarketDataEventPublisher implements MarketDataEventPublisher {

  @Override
  public Mono<Void> publish(MarketDataRefreshedEvent event) {
    return Mono.empty();
  }
}
