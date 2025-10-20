package dev.crypto.account.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.account.application.port.in.QueryAccountBalancesUseCase;
import dev.crypto.account.application.port.out.AccountBalanceSnapshotPort;
import dev.crypto.account.application.port.out.BinanceAccountPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountBalanceService implements QueryAccountBalancesUseCase {

  private final BinanceAccountPort binanceAccountPort;
  private final AccountBalanceSnapshotPort snapshotPort;

  @Override
  public Mono<JsonNode> handle() {
    return binanceAccountPort.fetchBalances()
        .flatMap(json -> snapshotPort.save(json)
              .onErrorResume(error -> {
                log.warn("Could not persist account snapshot: {}", error.getMessage());
                return Mono.empty();
              })
              .thenReturn(json))
        .onErrorResume(ex -> snapshotPort.findLatest()
            .doOnSubscribe(subscription -> log.warn("Falling back to cached account balances due to {}", ex.getMessage()))
            .switchIfEmpty(Mono.error(ex)));
  }
}
