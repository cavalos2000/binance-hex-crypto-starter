package dev.crypto.marketdata.infra.adapter.in.web;

import dev.crypto.marketdata.application.dto.MarketDataResponse;
import dev.crypto.marketdata.application.dto.RefreshMarketDataRequest;
import dev.crypto.marketdata.application.mapper.MarketDataCommandMapper;
import dev.crypto.marketdata.application.port.in.MarketDataUseCase;
import dev.crypto.marketdata.domain.command.RefreshMarketDataIntent;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/marketdata", produces = MediaType.APPLICATION_JSON_VALUE)
public class MarketDataController {

  private final MarketDataUseCase marketDataUseCase;
  private final MarketDataCommandMapper mapper;

  public MarketDataController(MarketDataUseCase marketDataUseCase,
                              MarketDataCommandMapper mapper) {
    this.marketDataUseCase = marketDataUseCase;
    this.mapper = mapper;
  }

  @GetMapping("/tickers/{symbol}")
  public Mono<MarketDataResponse> currentTicker(@PathVariable("symbol") String symbol,
                                                @RequestParam(name = "cachedOnly", defaultValue = "false") boolean cachedOnly) {
    MarketDataQuery query = mapper.toQuery(symbol, cachedOnly);
    return marketDataUseCase.currentTicker(query)
        .map(mapper::toResponse);
  }

  @PostMapping(path = "/tickers/refresh", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<MarketDataResponse> refreshTicker(@RequestBody @Valid RefreshMarketDataRequest request) {
    RefreshMarketDataIntent intent = mapper.toIntent(request);
    return marketDataUseCase.refreshTicker(intent)
        .map(mapper::toResponse);
  }
}
