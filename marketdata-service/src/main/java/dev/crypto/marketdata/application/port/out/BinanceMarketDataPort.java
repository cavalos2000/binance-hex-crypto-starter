package dev.crypto.marketdata.application.port.out;

import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataCommand;
import reactor.core.publisher.Mono;

public interface BinanceMarketDataPort {

  Mono<TickerSnapshot> fetchTicker(RefreshMarketDataCommand command);
}
