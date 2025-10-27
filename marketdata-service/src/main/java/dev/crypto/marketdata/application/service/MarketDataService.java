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
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class MarketDataService implements MarketDataUseCase {

  private static final Logger log = LoggerFactory.getLogger(MarketDataService.class);

  private final BinanceMarketDataPort marketDataPort;
  private final MarketDataCachePort cachePort;
  private final MarketDataEventPublisher eventPublisher;
  private final MarketDataCommandMapper mapper;
  private final MeterRegistry meterRegistry;
  private final Tracer tracer;

  public MarketDataService(BinanceMarketDataPort marketDataPort,
                           MarketDataCachePort cachePort,
                           MarketDataEventPublisher eventPublisher,
                           MarketDataCommandMapper mapper,
                           MeterRegistry meterRegistry,
                           Tracer tracer) {
    this.marketDataPort = marketDataPort;
    this.cachePort = cachePort;
    this.eventPublisher = eventPublisher;
    this.mapper = mapper;
    this.meterRegistry = meterRegistry;
    this.tracer = tracer;
  }

  @Override
  public Mono<TickerSnapshot> refreshTicker(RefreshMarketDataIntent intent) {
    RefreshMarketDataCommand command = mapper.toCommand(intent);
    Timer.Sample sample = Timer.start(meterRegistry);
    Span span = tracer.nextSpan().name("MarketDataService.refreshTicker")
        .tag("service", "marketdata-service")
        .tag("operation", "refreshTicker")
        .start();
    AtomicReference<String> result = new AtomicReference<>("success");
    AtomicReference<String> source = new AtomicReference<>("exchange");
    return Mono.using(
        () -> tracer.withSpan(span),
        scope -> marketDataPort.fetchTicker(command)
            .flatMap(snapshot -> cachePort.save(snapshot, command.ttl())
                .onErrorResume(ex -> {
                  log.warn("Could not cache market data for {}: {}", snapshot.symbol(), ex.getMessage());
                  return Mono.just(snapshot);
                }))
            .flatMap(snapshot -> eventPublisher.publish(MarketDataRefreshedEvent.fromSnapshot(snapshot))
                .onErrorResume(ex -> {
                  log.warn("Could not publish market data event for {}: {}", snapshot.symbol(), ex.getMessage());
                  return Mono.empty();
                })
                .thenReturn(snapshot))
            .onErrorResume(error -> {
              span.error(error);
              incrementError("refreshTicker", error);
              source.set("cache");
              MarketDataQuery fallbackQuery = mapper.toQuery(command.symbol(), true);
              return cachePort.findLatest(fallbackQuery)
                  .doOnSuccess(snapshot -> result.set("fallback"))
                  .switchIfEmpty(Mono.error(new IllegalStateException(
                      "No cached ticker available for " + command.symbol(), error)));
            })
            .doOnError(error -> result.set("error"))
            .doFinally(signal -> finalizeObservation(sample, span, "refreshTicker", result.get(), source.get(), signal)),
        Tracer.SpanInScope::close
    );
  }

  @Override
  public Mono<TickerSnapshot> currentTicker(MarketDataQuery query) {
    Timer.Sample sample = Timer.start(meterRegistry);
    Span span = tracer.nextSpan().name("MarketDataService.currentTicker")
        .tag("service", "marketdata-service")
        .tag("operation", "currentTicker")
        .start();
    AtomicReference<String> result = new AtomicReference<>("success");
    AtomicReference<String> source = new AtomicReference<>("cache");
    return Mono.using(
        () -> tracer.withSpan(span),
        scope -> cachePort.findLatest(query)
            .switchIfEmpty(Mono.defer(() -> {
              source.set("refresh");
              return refreshTicker(new RefreshMarketDataIntent(query.symbol(), false, Optional.empty()));
            }))
            .doOnError(error -> {
              result.set("error");
              span.error(error);
              incrementError("currentTicker", error);
            })
            .doFinally(signal -> finalizeObservation(sample, span, "currentTicker", result.get(), source.get(), signal)),
        Tracer.SpanInScope::close
    );
  }

  private void finalizeObservation(Timer.Sample sample,
                                   Span span,
                                   String operation,
                                   String result,
                                   String source,
                                   SignalType signal) {
    recordDuration(sample, operation, result, source);
    span.tag("result", result);
    span.tag("source", source);
    span.tag("signal", signal.name());
    span.end();
  }

  private void recordDuration(Timer.Sample sample, String operation, String result, String source) {
    sample.stop(Timer.builder("binance_hex_operation_latency")
        .description("Latency for service operations")
        .tags("service", "marketdata-service", "operation", operation, "result", result, "source", source)
        .publishPercentileHistogram()
        .register(meterRegistry));
  }

  private void incrementError(String operation, Throwable error) {
    meterRegistry.counter("binance_hex_operation_errors",
        "service", "marketdata-service",
        "operation", operation,
        "exception", error.getClass().getSimpleName())
        .increment();
  }
}
