package dev.crypto.binance.props;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "binance")
public record BinanceProperties(
    String base,
    String wsBase,
    String apiKey,
    String apiSecret,
    @DefaultValue("PT3S") Duration connectTimeout,
    @DefaultValue("PT5S") Duration readTimeout
) {
  public String baseOrDefault() {
    return base != null && !base.isBlank() ? base : "https://testnet.binance.vision";
  }

  public String wsBaseOrDefault() {
    return wsBase != null && !wsBase.isBlank() ? wsBase : "wss://testnet.binance.vision/ws";
  }

  public String apiKeyOrEmpty() {
    return apiKey != null ? apiKey : "";
  }

  public String apiSecretOrEmpty() {
    return apiSecret != null ? apiSecret : "";
  }

  public Duration connectTimeoutOrDefault() {
    return connectTimeout != null ? connectTimeout : Duration.ofSeconds(3);
  }

  public Duration readTimeoutOrDefault() {
    return readTimeout != null ? readTimeout : Duration.ofSeconds(5);
  }
}
