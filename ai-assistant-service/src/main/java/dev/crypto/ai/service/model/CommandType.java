package dev.crypto.ai.service.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CommandType {
  PLACE_ORDER,
  GET_LAST_PRICE,
  GET_BALANCE,
  UNKNOWN;

  @JsonCreator
  public static CommandType fromValue(String value) {
    if (value == null) {
      return UNKNOWN;
    }
    for (CommandType type : values()) {
      if (type.name().equalsIgnoreCase(value)) {
        return type;
      }
    }
    return UNKNOWN;
  }

  @JsonValue
  public String toJson() {
    return this == UNKNOWN ? "UNKNOWN" : name();
  }
}
