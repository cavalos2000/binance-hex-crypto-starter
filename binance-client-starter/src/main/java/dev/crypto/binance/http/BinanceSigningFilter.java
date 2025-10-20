package dev.crypto.binance.http;

import dev.crypto.binance.auth.BinanceSigner;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class BinanceSigningFilter implements ExchangeFilterFunction {

  private final BinanceSigner signer;

  public BinanceSigningFilter(BinanceSigner signer) {
    this.signer = signer;
  }

  @Override
  public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
    URI originalUri = request.url();

    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUri(originalUri);
    MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
    uriBuilder.build(true).getQueryParams().forEach((key, values) -> queryParams.put(key, values));

    if (!queryParams.containsKey("timestamp")) {
      queryParams.add("timestamp", String.valueOf(System.currentTimeMillis()));
    }

    String queryString = queryParams.entrySet().stream()
        .flatMap(entry -> entry.getValue().stream()
            .map(value -> entry.getKey() + "=" + UriUtils.encode(value, StandardCharsets.UTF_8)))
        .collect(Collectors.joining("&"));

    String signature = signer.sign(queryString);

    URI mutatedUri = UriComponentsBuilder.fromUri(originalUri)
        .replaceQuery(queryString + "&signature=" + signature)
        .build(true)
        .toUri();

    ClientRequest mutatedRequest = ClientRequest.from(request)
        .url(mutatedUri)
        .build();

    return next.exchange(mutatedRequest);
  }
}
