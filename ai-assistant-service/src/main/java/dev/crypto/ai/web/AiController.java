package dev.crypto.ai.web;

import dev.crypto.ai.service.TradingAssistantService;
import dev.crypto.ai.web.dto.AiChatRequest;
import dev.crypto.ai.web.dto.AiChatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/ai", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class AiController {

  private final TradingAssistantService tradingAssistantService;

  @PostMapping(path = "/commands", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<AiChatResponse> compileAndExecute(@RequestBody @Valid AiChatRequest request) {
    return tradingAssistantService.handleConversation(request.message());
  }
}
