package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
    int id,
    Instant at,
    String buyerUserName,
    String marketKey,
    String marketName,
    long quantity,
    BigDecimal sharesCost,
    BigDecimal commission,
    String sellerUserName) {

  public Trade(
      int id,
      Instant at,
      String buyerUserName,
      String marketKey,
      String marketName,
      long quantity,
      BigDecimal sharesCost,
      BigDecimal commission) {
    this(id, at, buyerUserName, marketKey, marketName, quantity, sharesCost, commission, null);
  }

  public BigDecimal totalPaid() {
    return sharesCost.add(commission);
  }
}
