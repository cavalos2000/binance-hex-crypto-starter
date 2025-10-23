package dev.crypto.account.application.port.out;

import dev.crypto.account.domain.event.AccountBalanceRefreshedEvent;
import reactor.core.publisher.Mono;

public interface AccountEventPublisher {

  Mono<Void> publish(AccountBalanceRefreshedEvent event);
}
