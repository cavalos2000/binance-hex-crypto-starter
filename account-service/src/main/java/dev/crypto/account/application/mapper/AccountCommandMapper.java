package dev.crypto.account.application.mapper;

import dev.crypto.account.application.dto.AccountBalanceResponse;
import dev.crypto.account.application.dto.RefreshAccountBalanceRequest;
import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.AssetBalance;
import dev.crypto.account.domain.command.RefreshAccountBalanceCommand;
import dev.crypto.account.domain.command.RefreshAccountBalanceIntent;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class AccountCommandMapper {

  public RefreshAccountBalanceIntent toIntent(RefreshAccountBalanceRequest request) {
    Optional<Duration> ttl = Optional.ofNullable(request.ttlSeconds())
        .filter(seconds -> seconds > 0)
        .map(Duration::ofSeconds);
    return new RefreshAccountBalanceIntent(request.accountId(), request.forceOrDefault(), ttl);
  }

  public RefreshAccountBalanceCommand toCommand(RefreshAccountBalanceIntent intent) {
    return new RefreshAccountBalanceCommand(intent.accountId(), intent.forceRefresh(), intent.ttl());
  }

  public AccountBalancesQuery toQuery(String accountId, boolean cachedOnly) {
    return new AccountBalancesQuery(accountId, cachedOnly);
  }

  public AccountBalanceResponse toResponse(AccountBalanceSnapshot snapshot) {
    List<AccountBalanceResponse.AssetBalanceResponse> balances = snapshot.balances().stream()
        .map(this::toResponse)
        .toList();
    return new AccountBalanceResponse(snapshot.accountId(), snapshot.fetchedAt(), balances);
  }

  private AccountBalanceResponse.AssetBalanceResponse toResponse(AssetBalance balance) {
    return new AccountBalanceResponse.AssetBalanceResponse(balance.asset(), balance.free(), balance.locked());
  }
}
