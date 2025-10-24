package dev.crypto.marketdata.infra.adapter.out.event.repository;

import dev.crypto.marketdata.infra.adapter.out.event.document.MarketDataOutboxDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface MarketDataOutboxRepository extends ReactiveMongoRepository<MarketDataOutboxDocument, String> {
}
