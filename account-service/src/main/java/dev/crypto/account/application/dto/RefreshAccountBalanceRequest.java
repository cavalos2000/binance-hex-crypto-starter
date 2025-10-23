package dev.crypto.account.application.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshAccountBalanceRequest(
    @NotBlank String accountId,
    Boolean force,
    Long ttlSeconds
) {

  public boolean forceOrDefault() {
    return Boolean.TRUE.equals(force);
  }
}
