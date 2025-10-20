package dev.crypto.ai.service.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TradingCommand(
    @JsonProperty("type") CommandType type,
    @JsonProperty("placeOrder") PlaceOrderCommand placeOrder,
    @JsonProperty("getLastPrice") GetLastPriceCommand getLastPrice,
    @JsonProperty("getBalance") GetBalanceCommand getBalance
) {}
