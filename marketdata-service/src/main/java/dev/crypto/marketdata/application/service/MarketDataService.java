package dev.crypto.marketdata.application.service;

import dev.crypto.marketdata.application.mapper.MarketDataCommandMapper;
import dev.crypto.marketdata.application.port.in.MarketDataUseCase;
import dev.crypto.marketdata.application.port.out.BinanceMarketDataPort;
import dev.crypto.marketdata.application.port.out.MarketDataCachePort;
import dev.crypto.marketdata.application.port.out.MarketDataEventPublisher;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataCommand;
import dev.crypto.marketdata.domain.command.RefreshMarketDataIntent;
import dev.crypto.marketdata.domain.event.MarketDataRefreshedEvent;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
public class MarketDataService implements MarketDataUseCase {

  private static final Logger log = LoggerFactory.getLogger(MarketDataService.class);

  private final BinanceMarketDataPort marketDataPort;
  private final MarketDataCachePort cachePort;
  private final MarketDataEventPublisher eventPublisher;
  private final MarketDataCommandMapper mapper;

  public MarketDataService(BinanceMarketDataPort marketDataPort,
                           MarketDataCachePort cachePort,
                           MarketDataEventPublisher eventPublisher,
                           MarketDataCommandMapper mapper) {
    this.marketDataPort = marketDataPort;
    this.cachePort = cachePort;
    this.eventPublisher = eventPublisher;
    this.mapper = mapper;
  }

  @Override
  public Mono<TickerSnapshot> refreshTicker(RefreshMarketDataIntent intent) {
    RefreshMarketDataCommand command = mapper.toCommand(intent);
    return marketDataPort.fetchTicker(command)
        .flatMap(snapshot -> cachePort.save(snapshot)
            .onErrorResume(ex -> {
              log.warn("Could not cache market data for {}: {}", snapshot.symbol(), ex.getMessage());
              return Mono.just(snapshot);
            }))
        .flatMap(snapshot -> eventPublisher.publish(MarketDataRefreshedEvent.fromSnapshot(snapshot))
            .onErrorResume(ex -> {
              log.warn("Could not publish market data event for {}: {}", snapshot.symbol(), ex.getMessage());
              return Mono.empty();
            })
            .thenReturn(snapshot));
  }

  @Override
  public Mono<TickerSnapshot> currentTicker(MarketDataQuery query) {
    return cachePort.findLatest(query)
        .switchIfEmpty(refreshTicker(new RefreshMarketDataIntent(query.symbol(), false, Optional.empty())));
  }
}
