package dev.crypto.marketdata.infra.adapter.in.web;

import dev.crypto.marketdata.application.port.in.MarketDataStreamUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/md/stream")
@RequiredArgsConstructor
public class MarketDataStreamController {

  private final MarketDataStreamUseCase streamUseCase;

  @GetMapping(value = "/trade/{symbol}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<String> tradeStream(@PathVariable("symbol") String symbol) {
    return streamUseCase.tradeStream(symbol);
  }

  @GetMapping(value = "/bookTicker/{symbol}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<String> bookTickerStream(@PathVariable("symbol") String symbol) {
    return streamUseCase.bookTickerStream(symbol);
  }

  @GetMapping(value = "/custom", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<String> customStream(@RequestParam(name = "stream") String stream) {
    return streamUseCase.customStream(stream);
  }
}
