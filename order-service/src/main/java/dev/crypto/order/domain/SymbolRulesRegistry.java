package dev.crypto.order.domain;

import java.math.BigDecimal;
import java.util.Map;

public final class SymbolRulesRegistry {

  private static final SymbolRules DEFAULT_RULES = SymbolRules.of(
      8,
      8,
      8,
      new BigDecimal("0.00000001"),
      new BigDecimal("1"),
      new BigDecimal("10")
  );

  private static final Map<String, SymbolRules> RULES = Map.of(
      "BTCUSDT", SymbolRules.of(
          6,
          2,
          2,
          new BigDecimal("0.000100"),
          new BigDecimal("10"),
          new BigDecimal("10")
      )
  );

  private SymbolRulesRegistry() {
  }

  public static SymbolRules rulesFor(Symbol symbol) {
    return RULES.getOrDefault(symbol.value(), DEFAULT_RULES);
  }
}
