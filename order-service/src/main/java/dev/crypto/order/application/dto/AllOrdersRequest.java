package dev.crypto.order.application.dto;

import jakarta.validation.constraints.NotBlank;

public record AllOrdersRequest(
    @NotBlank(message = "symbol is required") String symbol,
    Long orderId,
    Long startTime,
    Long endTime,
    Integer limit,
    Long recvWindow
) {}
