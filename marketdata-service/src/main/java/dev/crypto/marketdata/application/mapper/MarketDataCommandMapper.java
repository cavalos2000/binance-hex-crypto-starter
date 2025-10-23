package dev.crypto.marketdata.application.mapper;

import dev.crypto.marketdata.application.dto.MarketDataResponse;
import dev.crypto.marketdata.application.dto.RefreshMarketDataRequest;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataCommand;
import dev.crypto.marketdata.domain.command.RefreshMarketDataIntent;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class MarketDataCommandMapper {

  public RefreshMarketDataIntent toIntent(RefreshMarketDataRequest request) {
    Optional<Duration> ttl = Optional.ofNullable(request.ttlSeconds())
        .filter(seconds -> seconds > 0)
        .map(Duration::ofSeconds);
    return new RefreshMarketDataIntent(request.symbol(), request.forceOrDefault(), ttl);
  }

  public RefreshMarketDataCommand toCommand(RefreshMarketDataIntent intent) {
    return new RefreshMarketDataCommand(intent.symbol(), intent.forceRefresh(), intent.ttl());
  }

  public MarketDataQuery toQuery(String symbol, boolean cachedOnly) {
    return new MarketDataQuery(symbol, cachedOnly);
  }

  public MarketDataResponse toResponse(TickerSnapshot snapshot) {
    return new MarketDataResponse(
        snapshot.symbol(),
        snapshot.fetchedAt(),
        snapshot.lastPrice(),
        snapshot.bidPrice(),
        snapshot.askPrice(),
        snapshot.volume()
    );
  }
}
