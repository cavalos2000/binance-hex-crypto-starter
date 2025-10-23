package dev.crypto.marketdata.application.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshMarketDataRequest(
    @NotBlank String symbol,
    Boolean force,
    Long ttlSeconds
) {

  public boolean forceOrDefault() {
    return Boolean.TRUE.equals(force);
  }
}
