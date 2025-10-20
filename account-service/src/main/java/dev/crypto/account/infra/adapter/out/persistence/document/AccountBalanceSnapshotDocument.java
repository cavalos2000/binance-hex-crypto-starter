package dev.crypto.account.infra.adapter.out.persistence.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "account_balance_snapshots")
public record AccountBalanceSnapshotDocument(
    @Id String id,
    Instant updatedAt,
    String payload
) {}
