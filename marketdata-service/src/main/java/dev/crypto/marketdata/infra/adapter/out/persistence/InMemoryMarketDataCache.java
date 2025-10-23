package dev.crypto.marketdata.infra.adapter.out.persistence;

import dev.crypto.marketdata.application.port.out.MarketDataCachePort;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryMarketDataCache implements MarketDataCachePort {

  private final Map<String, TickerSnapshot> cache = new ConcurrentHashMap<>();

  @Override
  public Mono<TickerSnapshot> save(TickerSnapshot snapshot) {
    cache.put(snapshot.symbol(), snapshot);
    return Mono.just(snapshot);
  }

  @Override
  public Mono<TickerSnapshot> findLatest(MarketDataQuery query) {
    TickerSnapshot snapshot = cache.get(query.symbol());
    return snapshot != null ? Mono.just(snapshot) : Mono.empty();
  }
}
