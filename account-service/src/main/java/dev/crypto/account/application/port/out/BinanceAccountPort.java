package dev.crypto.account.application.port.out;

import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.command.RefreshAccountBalanceCommand;
import reactor.core.publisher.Mono;

public interface BinanceAccountPort {

  Mono<AccountBalanceSnapshot> fetchBalances(RefreshAccountBalanceCommand command);
}
