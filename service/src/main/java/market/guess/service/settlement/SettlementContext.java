package market.guess.service.settlement;

import java.math.BigDecimal;
import market.guess.service.domain.Event;

public interface SettlementContext {
  BigDecimal settle(Event event, String winningOptionKey);
}
