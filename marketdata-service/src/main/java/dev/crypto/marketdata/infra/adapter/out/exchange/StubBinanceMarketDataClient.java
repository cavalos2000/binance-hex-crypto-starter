package dev.crypto.marketdata.infra.adapter.out.exchange;

import dev.crypto.marketdata.application.port.out.BinanceMarketDataPort;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.command.RefreshMarketDataCommand;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class StubBinanceMarketDataClient implements BinanceMarketDataPort {

  @Override
  public Mono<TickerSnapshot> fetchTicker(RefreshMarketDataCommand command) {
    TickerSnapshot snapshot = new TickerSnapshot(
        command.symbol().toUpperCase(),
        Instant.now(),
        new BigDecimal("30000.00"),
        new BigDecimal("29995.00"),
        new BigDecimal("30005.00"),
        new BigDecimal("120.5")
    );
    return Mono.just(snapshot);
  }
}
