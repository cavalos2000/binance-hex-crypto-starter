package dev.crypto.ai.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AiChatRequest(@NotBlank String message) {}
