package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
    long seq,
    Instant at,
    String userName,
    String optionKey,
    String optionName,
    long quantity,
    BigDecimal sharesCost,
    BigDecimal commission) {

  public BigDecimal totalPaid() {
    return sharesCost.add(commission);
  }
}
