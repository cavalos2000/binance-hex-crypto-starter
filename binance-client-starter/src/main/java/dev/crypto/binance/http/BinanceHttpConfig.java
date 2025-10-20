package dev.crypto.binance.http;

import dev.crypto.binance.auth.BinanceSigner;
import dev.crypto.binance.props.BinanceProperties;
import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@AutoConfiguration
@EnableConfigurationProperties(BinanceProperties.class)
public class BinanceHttpConfig {

  @Bean
  public BinanceSigner binanceSigner(BinanceProperties properties) {
    return new BinanceSigner(properties);
  }

  @Bean
  @Qualifier("binanceSigningFilter")
  public BinanceSigningFilter binanceSigningFilter(BinanceSigner signer) {
    return new BinanceSigningFilter(signer);
  }

  @Bean
  @Qualifier("binanceObservabilityFilter")
  public ExchangeFilterFunction binanceObservabilityFilter() {
    return (request, next) -> next.exchange(request)
        .doOnNext(response -> {
          // Hook for metrics/tracing if needed. Avoid logging sensitive data here.
        });
  }

  @Bean
  public WebClient binanceWebClient(WebClient.Builder builder,
                                    BinanceProperties properties) {
    HttpClient httpClient = HttpClient.create()
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) properties.connectTimeoutOrDefault().toMillis())
        .responseTimeout(properties.readTimeoutOrDefault());

    WebClient.Builder configured = builder
        .clone()
        .baseUrl(properties.baseOrDefault())
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .filter(binanceObservabilityFilter());

    if (StringUtils.hasText(properties.apiKeyOrEmpty())) {
      configured.defaultHeader("X-MBX-APIKEY", properties.apiKeyOrEmpty());
    }

    return configured.build();
  }

}
