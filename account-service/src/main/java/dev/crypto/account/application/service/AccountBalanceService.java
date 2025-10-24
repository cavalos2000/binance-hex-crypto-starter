package dev.crypto.account.application.service;

import dev.crypto.account.application.mapper.AccountCommandMapper;
import dev.crypto.account.application.port.in.AccountBalanceUseCase;
import dev.crypto.account.application.port.out.AccountEventPublisher;
import dev.crypto.account.application.port.out.BalanceSnapshotPort;
import dev.crypto.account.application.port.out.BinanceAccountPort;
import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.command.RefreshAccountBalanceCommand;
import dev.crypto.account.domain.command.RefreshAccountBalanceIntent;
import dev.crypto.account.domain.event.AccountBalanceRefreshedEvent;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.SpanInScope;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AccountBalanceService implements AccountBalanceUseCase {

  private static final Logger log = LoggerFactory.getLogger(AccountBalanceService.class);

  private final BinanceAccountPort binanceAccountPort;
  private final BalanceSnapshotPort balanceSnapshotPort;
  private final AccountEventPublisher accountEventPublisher;
  private final AccountCommandMapper mapper;
  private final MeterRegistry meterRegistry;
  private final Tracer tracer;

  public AccountBalanceService(BinanceAccountPort binanceAccountPort,
                               BalanceSnapshotPort balanceSnapshotPort,
                               AccountEventPublisher accountEventPublisher,
                               AccountCommandMapper mapper,
                               MeterRegistry meterRegistry,
                               Tracer tracer) {
    this.binanceAccountPort = binanceAccountPort;
    this.balanceSnapshotPort = balanceSnapshotPort;
    this.accountEventPublisher = accountEventPublisher;
    this.mapper = mapper;
    this.meterRegistry = meterRegistry;
    this.tracer = tracer;
  }

  @Override
  public Mono<AccountBalanceSnapshot> refreshBalances(RefreshAccountBalanceIntent intent) {
    RefreshAccountBalanceCommand command = mapper.toCommand(intent);
    Timer.Sample sample = Timer.start(meterRegistry);
    Span span = tracer.nextSpan().name("AccountBalanceService.refreshBalances")
        .tag("service", "account-service")
        .tag("operation", "refreshBalances")
        .start();
    AtomicReference<String> result = new AtomicReference<>("success");
    return Mono.using(
        () -> tracer.withSpan(span),
        scope -> binanceAccountPort.fetchBalances(command)
            .flatMap(snapshot -> balanceSnapshotPort.save(snapshot)
                .onErrorResume(ex -> {
                  log.warn("Could not persist account snapshot for {}: {}", command.accountId(), ex.getMessage());
                  return Mono.just(snapshot);
                }))
            .flatMap(snapshot -> accountEventPublisher.publish(AccountBalanceRefreshedEvent.fromSnapshot(snapshot))
                .onErrorResume(ex -> {
                  log.warn("Could not publish balance refreshed event for {}: {}", snapshot.accountId(), ex.getMessage());
                  return Mono.empty();
                })
                .thenReturn(snapshot))
            .doOnError(error -> {
              result.set("error");
              span.error(error);
              incrementError("refreshBalances", error);
            })
            .doFinally(signalType -> finalizeObservation(sample, span, "refreshBalances", result.get(), "binance", signalType)),
        SpanInScope::close
    );
  }

  @Override
  public Mono<AccountBalanceSnapshot> currentBalances(AccountBalancesQuery query) {
    Timer.Sample sample = Timer.start(meterRegistry);
    Span span = tracer.nextSpan().name("AccountBalanceService.currentBalances")
        .tag("service", "account-service")
        .tag("operation", "currentBalances")
        .start();
    AtomicReference<String> result = new AtomicReference<>("success");
    AtomicReference<String> source = new AtomicReference<>("cache");
    return Mono.using(
        () -> tracer.withSpan(span),
        scope -> balanceSnapshotPort.findLatest(query)
            .switchIfEmpty(Mono.defer(() -> {
              source.set("refresh");
              return refreshBalances(new RefreshAccountBalanceIntent(
                  query.accountId(),
                  false,
                  Optional.empty()
              ));
            }))
            .doOnError(error -> {
              result.set("error");
              span.error(error);
              incrementError("currentBalances", error);
            })
            .doFinally(signal -> finalizeObservation(sample, span, "currentBalances", result.get(), source.get(), signal)),
        SpanInScope::close
    );
  }

  private void finalizeObservation(Timer.Sample sample,
                                   Span span,
                                   String operation,
                                   String result,
                                   String source,
                                   SignalType signalType) {
    recordDuration(sample, operation, result, source);
    span.tag("result", result);
    span.tag("source", source);
    span.tag("signal", signalType.name());
    span.end();
  }

  private void recordDuration(Timer.Sample sample, String operation, String result, String source) {
    sample.stop(Timer.builder("binance_hex_operation_latency")
        .description("Latency for service operations")
        .tags("service", "account-service", "operation", operation, "result", result, "source", source)
        .publishPercentileHistogram()
        .register(meterRegistry));
  }

  private void incrementError(String operation, Throwable error) {
    meterRegistry.counter("binance_hex_operation_errors",
        "service", "account-service",
        "operation", operation,
        "exception", error.getClass().getSimpleName())
        .increment();
  }
}
