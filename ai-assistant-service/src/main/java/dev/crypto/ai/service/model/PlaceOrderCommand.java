package dev.crypto.ai.service.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlaceOrderCommand(
    @JsonProperty("symbol") String symbol,
    @JsonProperty("side") String side,
    @JsonProperty("orderType") String orderType,
    @JsonProperty("price") Double price,
    @JsonProperty("amountUsd") Double amountUsd,
    @JsonProperty("timeInForce") String timeInForce
) {}
