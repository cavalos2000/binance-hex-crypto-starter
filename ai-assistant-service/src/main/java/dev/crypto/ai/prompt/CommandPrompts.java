package dev.crypto.ai.prompt;

import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CommandPrompts {

  private static final String SYSTEM_PROMPT_LOCATION = "classpath:prompts/command-system.st";
  private static final String USER_PROMPT_LOCATION = "classpath:prompts/command-user.st";

  private final String systemPrompt;
  private final String userPromptTemplate;

  public CommandPrompts(ResourceLoader resourceLoader) {
    this.systemPrompt = loadResource(resourceLoader, SYSTEM_PROMPT_LOCATION);
    this.userPromptTemplate = loadResource(resourceLoader, USER_PROMPT_LOCATION);
  }

  public String system() {
    return systemPrompt;
  }

  public String renderUserMessage(String message, List<Document> hints) {
    String hintBlock = buildHintSection(hints);
    return userPromptTemplate
        .replace("{message}", message)
        .replace("{hints}", hintBlock);
  }

  private String buildHintSection(List<Document> hints) {
    if (CollectionUtils.isEmpty(hints)) {
      return "";
    }
    String lines = hints.stream()
        .map(document -> {
          Object intentValue = document.getMetadata().getOrDefault("intent", "UNKNOWN");
          String intent = intentValue != null ? intentValue.toString() : "UNKNOWN";
          String example = document.getText();
          return "- intent: " + intent + " | example: " + example;
        })
        .collect(Collectors.joining("\n"));
    return "Hints:\n" + lines;
  }

  private String loadResource(ResourceLoader resourceLoader, String location) {
    try {
      Resource resource = resourceLoader.getResource(location);
      return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8).trim();
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to load prompt template: " + location, ex);
    }
  }
}
