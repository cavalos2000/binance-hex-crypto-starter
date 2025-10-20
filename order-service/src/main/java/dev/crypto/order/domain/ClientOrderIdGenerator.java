package dev.crypto.order.domain;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ClientOrderIdGenerator {

  public String nextId() {
    return UUID.randomUUID().toString().replace("-", "");
  }
}
