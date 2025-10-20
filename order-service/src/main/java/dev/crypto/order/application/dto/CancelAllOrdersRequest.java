package dev.crypto.order.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelAllOrdersRequest(
    @NotBlank(message = "symbol is required") String symbol,
    Long recvWindow
) {}
