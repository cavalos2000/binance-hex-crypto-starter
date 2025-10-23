package dev.crypto.account.application.port.out;

import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import reactor.core.publisher.Mono;

public interface BalanceSnapshotPort {

  Mono<AccountBalanceSnapshot> save(AccountBalanceSnapshot snapshot);

  Mono<AccountBalanceSnapshot> findLatest(AccountBalancesQuery query);
}
