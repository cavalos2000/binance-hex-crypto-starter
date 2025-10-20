package dev.crypto.marketdata.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.marketdata.application.port.in.MarketDataRestQueryUseCase;
import dev.crypto.marketdata.application.port.out.BinanceMarketRestPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MarketDataRestService implements MarketDataRestQueryUseCase {

  private final BinanceMarketRestPort restPort;

  @Override
  public Mono<JsonNode> ping() {
    return restPort.get("/api/v3/ping", Map.of());
  }

  @Override
  public Mono<JsonNode> serverTime() {
    return restPort.get("/api/v3/time", Map.of());
  }

  @Override
  public Mono<JsonNode> exchangeInfo(String symbol, List<String> symbols, List<String> permissions) {
    Map<String, Object> params = new LinkedHashMap<>();
    putIfHasText(params, "symbol", symbol);
    putIfList(params, "symbols", symbols);
    putIfList(params, "permissions", permissions);
    return restPort.get("/api/v3/exchangeInfo", params);
  }

  @Override
  public Mono<JsonNode> orderBook(String symbol, Integer limit) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfNotNull(params, "limit", limit);
    return restPort.get("/api/v3/depth", params);
  }

  @Override
  public Mono<JsonNode> recentTrades(String symbol, Integer limit) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfNotNull(params, "limit", limit);
    return restPort.get("/api/v3/trades", params);
  }

  @Override
  public Mono<JsonNode> historicalTrades(String symbol, Integer limit, String fromId) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfNotNull(params, "limit", limit);
    putIfHasText(params, "fromId", fromId);
    return restPort.get("/api/v3/historicalTrades", params);
  }

  @Override
  public Mono<JsonNode> aggregateTrades(String symbol, String fromId, Long startTime, Long endTime, Integer limit) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfHasText(params, "fromId", fromId);
    putIfNotNull(params, "startTime", startTime);
    putIfNotNull(params, "endTime", endTime);
    putIfNotNull(params, "limit", limit);
    return restPort.get("/api/v3/aggTrades", params);
  }

  @Override
  public Mono<JsonNode> klines(String symbol, String interval, Integer limit, Long startTime, Long endTime) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfHasText(params, "interval", interval);
    putIfNotNull(params, "limit", limit);
    putIfNotNull(params, "startTime", startTime);
    putIfNotNull(params, "endTime", endTime);
    return restPort.get("/api/v3/klines", params);
  }

  @Override
  public Mono<JsonNode> uiKlines(String symbol, String interval, Integer limit, Long startTime, Long endTime) {
    Map<String, Object> params = requiredSymbol(symbol);
    putIfHasText(params, "interval", interval);
    putIfNotNull(params, "limit", limit);
    putIfNotNull(params, "startTime", startTime);
    putIfNotNull(params, "endTime", endTime);
    return restPort.get("/api/v3/uiKlines", params);
  }

  @Override
  public Mono<JsonNode> averagePrice(String symbol) {
    return restPort.get("/api/v3/avgPrice", requiredSymbol(symbol));
  }

  @Override
  public Mono<JsonNode> ticker24h(String symbol, List<String> symbols, String type) {
    Map<String, Object> params = new LinkedHashMap<>();
    putIfHasText(params, "symbol", symbol);
    putIfList(params, "symbols", symbols);
    putIfHasText(params, "type", type);
    return restPort.get("/api/v3/ticker/24hr", params);
  }

  @Override
  public Mono<JsonNode> tickerPrice(String symbol, List<String> symbols) {
    Map<String, Object> params = new LinkedHashMap<>();
    putIfHasText(params, "symbol", symbol);
    putIfList(params, "symbols", symbols);
    return restPort.get("/api/v3/ticker/price", params);
  }

  @Override
  public Mono<JsonNode> bookTicker(String symbol, List<String> symbols) {
    Map<String, Object> params = new LinkedHashMap<>();
    putIfHasText(params, "symbol", symbol);
    putIfList(params, "symbols", symbols);
    return restPort.get("/api/v3/ticker/bookTicker", params);
  }

  @Override
  public Mono<JsonNode> rollingWindowTicker(String symbol, List<String> symbols, String windowSize, String type) {
    Map<String, Object> params = new LinkedHashMap<>();
    putIfHasText(params, "symbol", symbol);
    putIfList(params, "symbols", symbols);
    putIfHasText(params, "windowSize", windowSize);
    putIfHasText(params, "type", type);
    return restPort.get("/api/v3/ticker", params);
  }

  private Map<String, Object> requiredSymbol(String symbol) {
    if (!StringHasText(symbol)) {
      throw new IllegalArgumentException("symbol is required");
    }
    return new LinkedHashMap<>(Map.of("symbol", symbol));
  }

  private void putIfHasText(Map<String, Object> params, String key, String value) {
    if (StringHasText(value)) {
      params.put(key, value);
    }
  }

  private void putIfList(Map<String, Object> params, String key, List<String> values) {
    List<String> normalized = normalize(values);
    if (!normalized.isEmpty()) {
      params.put(key, toJsonArray(normalized));
    }
  }

  private void putIfNotNull(Map<String, Object> params, String key, Object value) {
    if (Objects.nonNull(value)) {
      params.put(key, value);
    }
  }

  private boolean StringHasText(String value) {
    return value != null && !value.isBlank();
  }

  private String toJsonArray(List<String> values) {
    return values.stream()
        .filter(this::StringHasText)
        .map(value -> "\"" + value + "\"")
        .reduce(new StringBuilder("["),
            (builder, value) -> {
              if (builder.length() > 1) {
                builder.append(',');
              }
              builder.append(value);
              return builder;
            },
            StringBuilder::append)
        .append(']')
        .toString();
  }

  private List<String> normalize(List<String> values) {
    if (values == null || values.isEmpty()) {
      return List.of();
    }
    return values.stream()
        .filter(this::StringHasText)
        .flatMap(value -> value.contains(",")
            ? java.util.Arrays.stream(value.split(","))
            : java.util.stream.Stream.of(value))
        .map(String::trim)
        .filter(this::StringHasText)
        .toList();
  }
}
