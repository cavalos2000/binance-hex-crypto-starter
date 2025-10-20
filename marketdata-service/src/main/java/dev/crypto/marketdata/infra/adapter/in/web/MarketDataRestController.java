package dev.crypto.marketdata.infra.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.marketdata.application.port.in.MarketDataRestQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping(path = "/md", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MarketDataRestController {

  private final MarketDataRestQueryUseCase useCase;

  @GetMapping("/ping")
  public Mono<JsonNode> ping() {
    return useCase.ping();
  }

  @GetMapping("/time")
  public Mono<JsonNode> serverTime() {
    return useCase.serverTime();
  }

  @GetMapping("/exchangeInfo")
  public Mono<JsonNode> exchangeInfo(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "symbols", required = false) List<String> symbols,
      @RequestParam(name = "permissions", required = false) List<String> permissions) {
    return useCase.exchangeInfo(symbol, symbols, permissions);
  }

  @GetMapping("/depth")
  public Mono<JsonNode> orderBook(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "limit", required = false) Integer limit) {
    return useCase.orderBook(symbol, limit);
  }

  @GetMapping("/trades")
  public Mono<JsonNode> recentTrades(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "limit", required = false) Integer limit) {
    return useCase.recentTrades(symbol, limit);
  }

  @GetMapping("/historicalTrades")
  public Mono<JsonNode> historicalTrades(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "limit", required = false) Integer limit,
      @RequestParam(name = "fromId", required = false) String fromId) {
    return useCase.historicalTrades(symbol, limit, fromId);
  }

  @GetMapping("/aggTrades")
  public Mono<JsonNode> aggregateTrades(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "fromId", required = false) String fromId,
      @RequestParam(name = "startTime", required = false) Long startTime,
      @RequestParam(name = "endTime", required = false) Long endTime,
      @RequestParam(name = "limit", required = false) Integer limit) {
    return useCase.aggregateTrades(symbol, fromId, startTime, endTime, limit);
  }

  @GetMapping("/klines")
  public Mono<JsonNode> klines(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "interval") String interval,
      @RequestParam(name = "limit", required = false) Integer limit,
      @RequestParam(name = "startTime", required = false) Long startTime,
      @RequestParam(name = "endTime", required = false) Long endTime) {
    return useCase.klines(symbol, interval, limit, startTime, endTime);
  }

  @GetMapping("/uiKlines")
  public Mono<JsonNode> uiKlines(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "interval") String interval,
      @RequestParam(name = "limit", required = false) Integer limit,
      @RequestParam(name = "startTime", required = false) Long startTime,
      @RequestParam(name = "endTime", required = false) Long endTime) {
    return useCase.uiKlines(symbol, interval, limit, startTime, endTime);
  }

  @GetMapping("/avgPrice")
  public Mono<JsonNode> averagePrice(@RequestParam(name = "symbol") String symbol) {
    return useCase.averagePrice(symbol);
  }

  @GetMapping("/ticker/24hr")
  public Mono<JsonNode> ticker24h(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "symbols", required = false) List<String> symbols,
      @RequestParam(name = "type", required = false) String type) {
    return useCase.ticker24h(symbol, symbols, type);
  }

  @GetMapping("/ticker/price")
  public Mono<JsonNode> tickerPrice(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "symbols", required = false) List<String> symbols) {
    return useCase.tickerPrice(symbol, symbols);
  }

  @GetMapping("/ticker/bookTicker")
  public Mono<JsonNode> bookTicker(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "symbols", required = false) List<String> symbols) {
    return useCase.bookTicker(symbol, symbols);
  }

  @GetMapping("/ticker/rolling")
  public Mono<JsonNode> rollingTicker(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "symbols", required = false) List<String> symbols,
      @RequestParam(name = "windowSize", required = false) String windowSize,
      @RequestParam(name = "type", required = false) String type) {
    return useCase.rollingWindowTicker(symbol, symbols, windowSize, type);
  }
}
