package dev.crypto.marketdata.application.service;

import dev.crypto.marketdata.application.port.in.MarketDataStreamUseCase;
import dev.crypto.marketdata.application.port.out.BinanceMarketStreamPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class MarketDataStreamService implements MarketDataStreamUseCase {

  private final BinanceMarketStreamPort streamPort;

  @Override
  public Flux<String> tradeStream(String symbol) {
    return streamPort.subscribe(symbol.toLowerCase() + "@trade");
  }

  @Override
  public Flux<String> bookTickerStream(String symbol) {
    return streamPort.subscribe(symbol.toLowerCase() + "@bookTicker");
  }

  @Override
  public Flux<String> customStream(String rawStream) {
    return streamPort.subscribe(rawStream);
  }
}
