package dev.crypto.marketdata.infra.adapter.out.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.marketdata.application.port.out.MarketDataEventPublisher;
import dev.crypto.marketdata.domain.event.MarketDataRefreshedEvent;
import dev.crypto.marketdata.infra.adapter.out.event.document.MarketDataOutboxDocument;
import dev.crypto.marketdata.infra.adapter.out.event.repository.MarketDataOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class MongoMarketDataEventPublisher implements MarketDataEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(MongoMarketDataEventPublisher.class);

  private final MarketDataOutboxRepository repository;
  private final ObjectMapper objectMapper;

  public MongoMarketDataEventPublisher(MarketDataOutboxRepository repository, ObjectMapper objectMapper) {
    this.repository = repository;
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<Void> publish(MarketDataRefreshedEvent event) {
    return Mono.fromCallable(() -> serializePayload(event))
        .flatMap(payload -> repository.save(new MarketDataOutboxDocument(
            null,
            event.getClass().getSimpleName(),
            event.symbol(),
            event.occurredAt(),
            payload
        )))
        .doOnError(ex -> log.error("Failed to persist market data outbox event for {}", event.symbol(), ex))
        .then();
  }

  private String serializePayload(MarketDataRefreshedEvent event) {
    try {
      return objectMapper.writeValueAsString(event.snapshot());
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Unable to serialize market data snapshot", e);
    }
  }
}
