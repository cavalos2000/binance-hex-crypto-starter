package dev.crypto.marketdata.infra.adapter.out.event.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "marketdata_outbox")
public record MarketDataOutboxDocument(
    @Id String id,
    String eventType,
    String symbol,
    Instant occurredAt,
    String payload
) {
}
