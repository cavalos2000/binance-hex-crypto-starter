package dev.crypto.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SemanticHintService {

  private final List<Example> examples = List.of(
      new Example(new Document("comprar btc a 100", Map.of("intent", "PLACE_ORDER"))),
      new Example(new Document("sell eth limit 2000", Map.of("intent", "PLACE_ORDER"))),
      new Example(new Document("quiero comprar bitcoin con 500 usdt", Map.of("intent", "PLACE_ORDER"))),
      new Example(new Document("precio actual de btcusdt", Map.of("intent", "GET_LAST_PRICE"))),
      new Example(new Document("cuanto cuesta bitcoin hoy", Map.of("intent", "GET_LAST_PRICE"))),
      new Example(new Document("quiero saber el balance usdt", Map.of("intent", "GET_BALANCE"))),
      new Example(new Document("balance disponible en tether", Map.of("intent", "GET_BALANCE")))
  );

  public List<Document> topMatches(String message, int maxResults) {
    if (!StringUtils.hasText(message)) {
      return List.of();
    }
    String normalized = normalize(message);
    Set<String> messageTokens = tokenize(normalized);

    return examples.stream()
        .map(example -> new Scored(example.document(), similarity(messageTokens, example.tokens())))
        .sorted(Comparator.comparing(Scored::score).reversed())
        .limit(Math.min(maxResults, examples.size()))
        .map(Scored::document)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public String dominantIntent(String message) {
    return topMatches(message, 3).stream()
        .map(Document::getMetadata)
        .map(metadata -> metadata.getOrDefault("intent", "UNKNOWN"))
        .collect(Collectors.groupingBy(Object::toString, Collectors.counting()))
        .entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
  }

  private double similarity(Set<String> left, Set<String> right) {
    if (left.isEmpty() || right.isEmpty()) {
      return 0.0;
    }
    long intersection = left.stream().filter(right::contains).count();
    long union = left.size() + right.size() - intersection;
    return union == 0 ? 0.0 : (double) intersection / union;
  }

  private Set<String> tokenize(String text) {
    return Set.of(text.split("\\s+")).stream()
        .filter(StringUtils::hasText)
        .collect(Collectors.toSet());
  }

  private String normalize(String text) {
    return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9 ]", " ").trim();
  }

  private record Example(Document document, Set<String> tokens) {
    Example(Document document) {
      this(document, Set.of(document.getText().toLowerCase(Locale.US).split("\\s+")));
    }
  }

  private record Scored(Document document, double score) {}
}
