package dev.crypto.marketdata.application.port.in;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

import java.util.List;

public interface MarketDataRestQueryUseCase {
  Mono<JsonNode> ping();
  Mono<JsonNode> serverTime();
  Mono<JsonNode> exchangeInfo(String symbol, List<String> symbols, List<String> permissions);
  Mono<JsonNode> orderBook(String symbol, Integer limit);
  Mono<JsonNode> recentTrades(String symbol, Integer limit);
  Mono<JsonNode> historicalTrades(String symbol, Integer limit, String fromId);
  Mono<JsonNode> aggregateTrades(String symbol, String fromId, Long startTime, Long endTime, Integer limit);
  Mono<JsonNode> klines(String symbol, String interval, Integer limit, Long startTime, Long endTime);
  Mono<JsonNode> uiKlines(String symbol, String interval, Integer limit, Long startTime, Long endTime);
  Mono<JsonNode> averagePrice(String symbol);
  Mono<JsonNode> ticker24h(String symbol, List<String> symbols, String type);
  Mono<JsonNode> tickerPrice(String symbol, List<String> symbols);
  Mono<JsonNode> bookTicker(String symbol, List<String> symbols);
  Mono<JsonNode> rollingWindowTicker(String symbol, List<String> symbols, String windowSize, String type);
}
