package dev.crypto.marketdata.infra.adapter.out.ws;

import dev.crypto.binance.props.BinanceProperties;
import dev.crypto.marketdata.application.port.out.BinanceMarketStreamPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.net.SocketException;
import java.net.URI;
import java.time.Duration;

@Slf4j
@Component
public class BinanceMarketWsClient implements BinanceMarketStreamPort {

  private final ReactorNettyWebSocketClient client;
  private final BinanceProperties properties;

  public BinanceMarketWsClient(ReactorNettyWebSocketClient client, BinanceProperties properties) {
    this.client = client;
    this.properties = properties;
  }

  @Override
  public Flux<String> subscribe(String stream) {
    return Flux.defer(() -> connect(stream))
        .retryWhen(Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(2))
            .maxBackoff(Duration.ofSeconds(30))
            .doBeforeRetry(signal -> log.warn("Retrying Binance WS stream {} (attempt {})", stream, signal.totalRetries() + 1)));
  }

  private Flux<String> connect(String stream) {
    String base = properties.wsBaseOrDefault();
    URI uri = URI.create(base.endsWith("/") ? base + stream : base + "/" + stream);

    return Flux.<String>create(sink -> {
      Disposable disposable = client.execute(uri, session -> {
            Flux<WebSocketMessage> pingFlux = Flux.interval(Duration.ofSeconds(20))
                .map(i -> session.pingMessage(factory -> factory.wrap(new byte[0])))
                .takeUntilOther(session.closeStatus().flux());

            Mono<Void> sendTask = session.send(pingFlux)
                .onErrorResume(error -> error instanceof SocketException ? Mono.empty() : Mono.error(error));

            Mono<Void> receiveTask = session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .doOnNext(message -> {
                  if (!sink.isCancelled()) {
                    sink.next(message);
                  }
                })
                .doOnError(error -> {
                  if (!sink.isCancelled()) {
                    sink.error(error);
                  }
                })
                .doOnComplete(() -> {
                  if (!sink.isCancelled()) {
                    sink.complete();
                  }
                })
                .then();

            return Mono.when(sendTask, receiveTask);
          })
          .subscribe(
              unused -> { },
              error -> {
                if (!sink.isCancelled()) {
                  if (error instanceof SocketException) {
                    sink.complete();
                  } else {
                    sink.error(error);
                  }
                }
              },
              () -> {
                if (!sink.isCancelled()) {
                  sink.complete();
                }
              });

      sink.onCancel(disposable::dispose);
      sink.onDispose(disposable::dispose);
    }).doOnSubscribe(sub -> log.debug("Subscribed to Binance WS stream {}", stream));
  }
}
