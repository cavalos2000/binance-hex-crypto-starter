package dev.crypto.account.infra.adapter.out.event.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "account_outbox")
public record AccountOutboxDocument(
    @Id String id,
    String eventType,
    String accountId,
    Instant occurredAt,
    String payload
) {
}
