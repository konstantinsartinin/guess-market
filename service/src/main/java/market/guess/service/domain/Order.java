package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Order(
    Instant at,
    Event event,
    Market market,
    String side,
    BigDecimal price,
    long quantity,
    String userName) {

  public Order(Instant at, Event event, Market market, BigDecimal price, long quantity) {
    this(at, event, market, "BUY", price, quantity, null);
  }
}
