package dev.crypto.marketdata.infra.adapter.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.marketdata.application.port.out.MarketDataCachePort;
import dev.crypto.marketdata.domain.TickerSnapshot;
import dev.crypto.marketdata.domain.query.MarketDataQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Optional;

@Component
public class RedisMarketDataCache implements MarketDataCachePort {

  private static final Logger log = LoggerFactory.getLogger(RedisMarketDataCache.class);
  private static final String KEY_PREFIX = "marketdata:ticker:";

  private final ReactiveStringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;

  public RedisMarketDataCache(ReactiveStringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<TickerSnapshot> save(TickerSnapshot snapshot, Optional<Duration> ttl) {
    String key = key(snapshot.symbol());
    return Mono.fromCallable(() -> objectMapper.writeValueAsString(snapshot))
        .flatMap(payload -> ttl.filter(duration -> !duration.isZero() && !duration.isNegative())
            .map(duration -> redisTemplate.opsForValue().set(key, payload, duration))
            .orElseGet(() -> redisTemplate.opsForValue().set(key, payload)))
        .doOnError(error -> log.warn("Failed to cache ticker {}", snapshot.symbol(), error))
        .thenReturn(snapshot);
  }

  @Override
  public Mono<TickerSnapshot> findLatest(MarketDataQuery query) {
    return redisTemplate.opsForValue().get(key(query.symbol()))
        .flatMap(payload -> Mono.fromCallable(() -> objectMapper.readValue(payload, TickerSnapshot.class)))
        .onErrorResume(JsonProcessingException.class, error -> {
          log.warn("Failed to deserialize ticker {} from cache", query.symbol(), error);
          return redisTemplate.delete(key(query.symbol())).then(Mono.empty());
        });
  }

  private String key(String symbol) {
    return KEY_PREFIX + symbol.toUpperCase();
  }
}
