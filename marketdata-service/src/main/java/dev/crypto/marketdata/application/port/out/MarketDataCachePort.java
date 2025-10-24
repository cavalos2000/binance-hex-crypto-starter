package dev.crypto.marketdata.application.port.out;

import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Optional;

public interface MarketDataCachePort {

  Mono<TickerSnapshot> save(TickerSnapshot snapshot, Optional<Duration> ttl);

  Mono<TickerSnapshot> findLatest(MarketDataQuery query);
}
