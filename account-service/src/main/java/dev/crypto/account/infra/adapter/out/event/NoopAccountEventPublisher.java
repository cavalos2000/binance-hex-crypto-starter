package dev.crypto.account.infra.adapter.out.event;

import dev.crypto.account.application.port.out.AccountEventPublisher;
import dev.crypto.account.domain.event.AccountBalanceRefreshedEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class NoopAccountEventPublisher implements AccountEventPublisher {

  @Override
  public Mono<Void> publish(AccountBalanceRefreshedEvent event) {
    return Mono.empty();
  }
}
