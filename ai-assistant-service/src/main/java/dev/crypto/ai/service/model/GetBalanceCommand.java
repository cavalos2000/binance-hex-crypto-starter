package dev.crypto.ai.service.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GetBalanceCommand(
    @JsonProperty("asset") String asset
) {}
