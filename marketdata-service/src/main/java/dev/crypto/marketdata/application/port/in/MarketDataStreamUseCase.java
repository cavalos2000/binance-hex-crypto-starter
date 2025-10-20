package dev.crypto.marketdata.application.port.in;

import reactor.core.publisher.Flux;

public interface MarketDataStreamUseCase {
  Flux<String> tradeStream(String symbol);
  Flux<String> bookTickerStream(String symbol);
  Flux<String> customStream(String rawStream);
}
