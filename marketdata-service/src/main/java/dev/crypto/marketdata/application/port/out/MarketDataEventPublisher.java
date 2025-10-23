package dev.crypto.marketdata.application.port.out;

import dev.crypto.marketdata.domain.event.MarketDataRefreshedEvent;
import reactor.core.publisher.Mono;

public interface MarketDataEventPublisher {

  Mono<Void> publish(MarketDataRefreshedEvent event);
}
