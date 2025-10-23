package dev.crypto.marketdata.application.port.out;

import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import reactor.core.publisher.Mono;

public interface MarketDataCachePort {

  Mono<TickerSnapshot> save(TickerSnapshot snapshot);

  Mono<TickerSnapshot> findLatest(MarketDataQuery query);
}
