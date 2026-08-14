package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
    int id,
    Instant at,
    String userName,
    String optionKey,
    String optionName,
    int quantity,
    BigDecimal sharesCost,
    BigDecimal commission) {

  public BigDecimal totalPaid() {
    return sharesCost.add(commission);
  }
}
