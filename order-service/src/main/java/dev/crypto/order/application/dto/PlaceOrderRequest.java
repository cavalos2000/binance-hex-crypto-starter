package dev.crypto.order.application.dto;

import dev.crypto.order.domain.NewOrderResponseType;
import dev.crypto.order.domain.OrderSide;
import dev.crypto.order.domain.OrderType;
import dev.crypto.order.domain.TimeInForce;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
    @NotBlank(message = "symbol is required") String symbol,
    @NotNull(message = "side is required") OrderSide side,
    @NotNull(message = "type is required") OrderType type,
    TimeInForce timeInForce,
    String quantity,
    String quoteOrderQty,
    String price,
    String stopPrice,
    String trailingDelta,
    String icebergQty,
    NewOrderResponseType newOrderRespType,
    Long recvWindow
) {}
