package dev.crypto.account.infra.adapter.in.web;

import dev.crypto.account.application.dto.AccountBalanceResponse;
import dev.crypto.account.application.dto.RefreshAccountBalanceRequest;
import dev.crypto.account.application.mapper.AccountCommandMapper;
import dev.crypto.account.application.port.in.AccountBalanceUseCase;
import dev.crypto.account.domain.command.RefreshAccountBalanceIntent;
import dev.crypto.account.domain.query.AccountBalancesQuery;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/accounts", produces = MediaType.APPLICATION_JSON_VALUE)
public class AccountController {

  private final AccountBalanceUseCase accountBalanceUseCase;
  private final AccountCommandMapper mapper;

  public AccountController(AccountBalanceUseCase accountBalanceUseCase,
                           AccountCommandMapper mapper) {
    this.accountBalanceUseCase = accountBalanceUseCase;
    this.mapper = mapper;
  }

  @GetMapping("/balances")
  public Mono<AccountBalanceResponse> currentBalances(@RequestParam("accountId") String accountId,
                                                       @RequestParam(name = "cachedOnly", defaultValue = "false") boolean cachedOnly) {
    AccountBalancesQuery query = mapper.toQuery(accountId, cachedOnly);
    return accountBalanceUseCase.currentBalances(query)
        .map(mapper::toResponse);
  }

  @PostMapping(path = "/balances/refresh", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<AccountBalanceResponse> refresh(@RequestBody @Valid RefreshAccountBalanceRequest request) {
    RefreshAccountBalanceIntent intent = mapper.toIntent(request);
    return accountBalanceUseCase.refreshBalances(intent)
        .map(mapper::toResponse);
  }
}
