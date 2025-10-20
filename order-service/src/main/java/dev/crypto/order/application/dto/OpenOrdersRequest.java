package dev.crypto.order.application.dto;

public record OpenOrdersRequest(
    String symbol,
    Long recvWindow
) {}
