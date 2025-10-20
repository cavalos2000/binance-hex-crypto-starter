package dev.crypto.binance.auth;

import dev.crypto.binance.props.BinanceProperties;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class BinanceSigner {

  private final BinanceProperties props;

  public BinanceSigner(BinanceProperties props) {
    this.props = props;
  }

  public String sign(String payload) {
    String secret = props.apiSecretOrEmpty();
    if (secret.isBlank()) {
      throw new IllegalStateException("Binance API secret not configured");
    }
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException("Failed to sign Binance payload", e);
    }
  }

  public String apiKey() {
    return props.apiKeyOrEmpty();
  }
}
