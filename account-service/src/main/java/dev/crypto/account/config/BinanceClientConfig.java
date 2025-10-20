package dev.crypto.account.config;

import dev.crypto.binance.http.BinanceSigningFilter;
import dev.crypto.binance.props.BinanceProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class BinanceClientConfig {

  @Bean("binanceSignedWebClient")
  public WebClient binanceSignedWebClient(WebClient.Builder builder,
                                          BinanceProperties properties,
                                          BinanceSigningFilter signingFilter,
                                          @Qualifier("binanceObservabilityFilter") ExchangeFilterFunction observabilityFilter) {
    WebClient.Builder configured = builder.clone()
        .baseUrl(properties.baseOrDefault())
        .filter(observabilityFilter)
        .filter(signingFilter);

    if (StringUtils.hasText(properties.apiKeyOrEmpty())) {
      configured.defaultHeader("X-MBX-APIKEY", properties.apiKeyOrEmpty());
    }

    return configured.build();
  }
}
