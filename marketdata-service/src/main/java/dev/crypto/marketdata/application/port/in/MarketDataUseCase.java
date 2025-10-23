package dev.crypto.marketdata.application.port.in;

import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataIntent;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import reactor.core.publisher.Mono;

public interface MarketDataUseCase {

  Mono<TickerSnapshot> refreshTicker(RefreshMarketDataIntent intent);

  Mono<TickerSnapshot> currentTicker(MarketDataQuery query);
}
