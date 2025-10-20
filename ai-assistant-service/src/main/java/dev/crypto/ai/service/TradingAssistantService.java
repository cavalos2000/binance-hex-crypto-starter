package dev.crypto.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.crypto.ai.prompt.CommandPrompts;
import dev.crypto.ai.service.model.CommandType;
import dev.crypto.ai.service.model.PlaceOrderCommand;
import dev.crypto.ai.service.model.TradingCommand;
import dev.crypto.ai.web.dto.AiChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradingAssistantService {

  private final ObjectMapper objectMapper;
  private final CommandPrompts commandPrompts;
  private final ChatClient chatClient;
  private final SemanticHintService semanticHintService;
  private final WebClient orderServiceClient;

  public Mono<AiChatResponse> handleConversation(String message) {
    if (!StringUtils.hasText(message)) {
      return Mono.error(new IllegalArgumentException("message is required"));
    }
    return Mono.fromCallable(() -> compileWithModel(message))
        .flatMap(ctx -> switch (ctx.command().type()) {
          case PLACE_ORDER -> executePlaceOrder(ctx.command());
          case GET_LAST_PRICE -> Mono.just(new AiChatResponse(
              CommandType.GET_LAST_PRICE,
              toJsonNode(ctx.command()),
              NullNode.getInstance(),
              "Consulta de precio aún no implementada, intenta más tarde."));
          case GET_BALANCE -> Mono.just(new AiChatResponse(
              CommandType.GET_BALANCE,
              toJsonNode(ctx.command()),
              NullNode.getInstance(),
              "Consulta de balance aún no implementada, intenta más tarde."));
          default -> Mono.just(new AiChatResponse(
              CommandType.UNKNOWN,
              toJsonNode(ctx.command()),
              NullNode.getInstance(),
              buildUnknownMessage(ctx)));
        })
        .onErrorResume(ex -> {
          log.warn("Failed to compile AI command", ex);
          ObjectNode errorNode = objectMapper.createObjectNode();
          errorNode.put("error", ex.getMessage());
          return Mono.just(new AiChatResponse(
              CommandType.UNKNOWN,
              NullNode.getInstance(),
              errorNode,
              "No pude entender el comando: " + ex.getMessage()));
        })
        .timeout(Duration.ofSeconds(30));
  }

  private CommandContext compileWithModel(String message) {
    List<Document> hints = semanticHintService.topMatches(message, 3);
    String userPrompt = commandPrompts.renderUserMessage(message, hints);
    String response = chatClient.prompt()
        .system(commandPrompts.system())
        .user(userPrompt)
        .call()
        .content();
    if (!StringUtils.hasText(response)) {
      throw new IllegalStateException("El modelo devolvió una respuesta vacía");
    }
    try {
      TradingCommand command = objectMapper.readValue(response, TradingCommand.class);
      return new CommandContext(command, hints);
    } catch (Exception ex) {
      throw new IllegalStateException("No pude parsear la respuesta del modelo: " + response, ex);
    }
  }

  private Mono<AiChatResponse> executePlaceOrder(TradingCommand command) {
    PlaceOrderCommand placeOrder = command.placeOrder();
    if (placeOrder == null) {
      return Mono.just(new AiChatResponse(
          CommandType.PLACE_ORDER,
          toJsonNode(command),
          NullNode.getInstance(),
          "El comando PLACE_ORDER llegó sin payload."));
    }

    Map<String, Object> requestBody = buildOrderRequest(placeOrder);
    return orderServiceClient.post()
        .uri("/orders/test")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(requestBody)
        .retrieve()
        .bodyToMono(JsonNode.class)
        .map(response -> new AiChatResponse(
            CommandType.PLACE_ORDER,
            toJsonNode(command),
            response,
            formatOrderConfirmation(placeOrder, response)))
        .onErrorResume(ex -> {
          log.warn("Order service call failed", ex);
          ObjectNode errorNode = objectMapper.createObjectNode();
          errorNode.put("error", ex.getMessage());
          return Mono.just(new AiChatResponse(
              CommandType.PLACE_ORDER,
              toJsonNode(command),
              errorNode,
              "No pude enviar la orden: " + ex.getMessage()));
        });
  }

  private Map<String, Object> buildOrderRequest(PlaceOrderCommand placeOrder) {
    Map<String, Object> payload = new LinkedHashMap<>();
    String symbol = normalizeSymbol(placeOrder.symbol());
    payload.put("symbol", symbol);
    payload.put("side", normalizeSide(placeOrder.side()));

    String orderType = normalizeOrderType(placeOrder.orderType(), placeOrder.price());
    payload.put("type", orderType);

    boolean limitOrder = "LIMIT".equals(orderType);
    if (limitOrder) {
      if (placeOrder.price() != null) {
        payload.put("price", formatDecimal(placeOrder.price()));
      }
      payload.put("timeInForce", resolveTimeInForce(placeOrder.timeInForce(), true));
    } else {
      String timeInForce = resolveTimeInForce(placeOrder.timeInForce(), false);
      if (timeInForce != null) {
        payload.put("timeInForce", timeInForce);
      }
    }

    if (placeOrder.amountUsd() != null) {
      payload.put("quoteOrderQty", formatDecimal(placeOrder.amountUsd()));
    }

    payload.put("recvWindow", 5000);
    return payload;
  }

  private String formatOrderConfirmation(PlaceOrderCommand placeOrder, JsonNode response) {
    StringBuilder sb = new StringBuilder("Orden enviada: ");
    String orderType = normalizeOrderType(placeOrder.orderType(), placeOrder.price());
    sb.append(normalizeSide(placeOrder.side()))
        .append(" ")
        .append(normalizeSymbol(placeOrder.symbol()))
        .append(" [")
        .append(orderType)
        .append("]");
    if (placeOrder.amountUsd() != null) {
      sb.append(" por ").append(formatDecimal(placeOrder.amountUsd())).append(" USD");
    }
    if (placeOrder.price() != null) {
      sb.append(" @ ").append(formatDecimal(placeOrder.price()));
    }
    if (response.hasNonNull("status")) {
      sb.append(" (").append(response.get("status").asText()).append(")");
    }
    return sb.toString();
  }

  private JsonNode toJsonNode(TradingCommand command) {
    return objectMapper.valueToTree(command);
  }

  private String buildUnknownMessage(CommandContext ctx) {
    if (CollectionUtils.isEmpty(ctx.hints())) {
      return "No pude entender el comando.";
    }
    String hintText = ctx.hints().stream()
        .map(document -> {
          Object intentValue = document.getMetadata().getOrDefault("intent", "UNKNOWN");
          String intent = intentValue != null ? intentValue.toString() : "UNKNOWN";
          return "- intent: " + intent + " | example: " + document.getText();
        })
        .collect(Collectors.joining("\n"));
    return "No pude entender el comando. Hints:\n" + hintText;
  }

  private record CommandContext(TradingCommand command,
                                List<Document> hints) {}

  private String normalizeSymbol(String symbol) {
    if (!StringUtils.hasText(symbol)) {
      return symbol;
    }
    return symbol.replace("-", "").replace("/", "").toUpperCase(Locale.US);
  }

  private String normalizeOrderType(String orderType, Double price) {
    if (StringUtils.hasText(orderType)) {
      String normalized = orderType.trim().toUpperCase(Locale.US);
      if ("MARKET".equals(normalized) || "LIMIT".equals(normalized)) {
        return normalized;
      }
    }
    return price != null ? "LIMIT" : "MARKET";
  }

  private String normalizeSide(String side) {
    if (!StringUtils.hasText(side)) {
      return "BUY";
    }
    return side.toUpperCase(Locale.US);
  }

  private String resolveTimeInForce(String timeInForce, boolean limitOrder) {
    if (StringUtils.hasText(timeInForce)) {
      return timeInForce.toUpperCase(Locale.US);
    }
    return limitOrder ? "GTC" : null;
  }

  private String formatDecimal(Double value) {
    if (value == null) {
      return null;
    }
    return BigDecimal.valueOf(value)
        .setScale(8, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString();
  }
}
