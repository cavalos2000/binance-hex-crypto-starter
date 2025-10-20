package dev.crypto.order.domain;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class Order {
  String clientOrderId;
  String symbol;
  OrderSide side;
  OrderType type;
  String quantity;
  String price;  // optional for market
  String status; // NEW / ACK / FILLED / REJECTED etc.
}
