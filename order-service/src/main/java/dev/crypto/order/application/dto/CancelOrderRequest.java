package dev.crypto.order.application.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record CancelOrderRequest(
    @NotBlank(message = "symbol is required") String symbol,
    Long orderId,
    String origClientOrderId,
    String newClientOrderId,
    Long recvWindow
) {
  public void validateIdentifiers() {
    if (orderId == null && (origClientOrderId == null || origClientOrderId.isBlank())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId or origClientOrderId must be provided");
    }
  }
}
