package dev.crypto.account.application.port.in;

import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.command.RefreshAccountBalanceIntent;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import reactor.core.publisher.Mono;

public interface AccountBalanceUseCase {

  Mono<AccountBalanceSnapshot> refreshBalances(RefreshAccountBalanceIntent intent);

  Mono<AccountBalanceSnapshot> currentBalances(AccountBalancesQuery query);
}
