package dev.crypto.account.infra.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.account.application.port.in.QueryAccountBalancesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final QueryAccountBalancesUseCase queryAccountBalancesUseCase;

  @GetMapping(value = "/balances", produces = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> balances() {
    return queryAccountBalancesUseCase.handle();
  }
}
