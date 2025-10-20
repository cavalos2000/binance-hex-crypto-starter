package dev.crypto.ai.web.dto;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.ai.service.model.CommandType;

public record AiChatResponse(CommandType type,
                             JsonNode command,
                             JsonNode upstreamResponse,
                             String message) {}
