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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
public class AccountBalanceService implements AccountBalanceUseCase {

  private static final Logger log = LoggerFactory.getLogger(AccountBalanceService.class);

  private final BinanceAccountPort binanceAccountPort;
  private final BalanceSnapshotPort balanceSnapshotPort;
  private final AccountEventPublisher accountEventPublisher;
  private final AccountCommandMapper mapper;

  public AccountBalanceService(BinanceAccountPort binanceAccountPort,
                               BalanceSnapshotPort balanceSnapshotPort,
                               AccountEventPublisher accountEventPublisher,
                               AccountCommandMapper mapper) {
    this.binanceAccountPort = binanceAccountPort;
    this.balanceSnapshotPort = balanceSnapshotPort;
    this.accountEventPublisher = accountEventPublisher;
    this.mapper = mapper;
  }

  @Override
  public Mono<AccountBalanceSnapshot> refreshBalances(RefreshAccountBalanceIntent intent) {
    RefreshAccountBalanceCommand command = mapper.toCommand(intent);
    return binanceAccountPort.fetchBalances(command)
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
            .thenReturn(snapshot));
  }

  @Override
  public Mono<AccountBalanceSnapshot> currentBalances(AccountBalancesQuery query) {
    return balanceSnapshotPort.findLatest(query)
        .switchIfEmpty(refreshBalances(new RefreshAccountBalanceIntent(
            query.accountId(),
            false,
            Optional.empty()
        )));
  }
}
