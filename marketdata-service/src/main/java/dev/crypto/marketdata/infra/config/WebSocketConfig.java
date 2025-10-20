package dev.crypto.marketdata.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebSocketConfig {

  @Bean
  public ReactorNettyWebSocketClient reactorNettyWebSocketClient() {
    HttpClient httpClient = HttpClient.create()
        .keepAlive(true)
        .option(io.netty.channel.ChannelOption.CONNECT_TIMEOUT_MILLIS, 10_000)
        .doOnConnected(conn -> conn
            .addHandlerLast(new io.netty.handler.timeout.ReadTimeoutHandler(60))
            .addHandlerLast(new io.netty.handler.timeout.WriteTimeoutHandler(60)));

    return new ReactorNettyWebSocketClient(httpClient);
  }
}
