package dev.crypto.marketdata.application.port.out;

import reactor.core.publisher.Flux;

public interface BinanceMarketStreamPort {
  Flux<String> subscribe(String stream);
}
