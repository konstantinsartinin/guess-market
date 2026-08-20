package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import market.guess.model.event.MechanismType;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.helpers.BigDecimalOptions;

public sealed interface TradingMechanism permits LmsrTradingMechanism, OrderBookTradingMechanism {

  MechanismType getType();

  List<Trade> buy(Event event, Market market, Instant at, long quantity);

  BigDecimal[] prices();

  /** The subsidy needed to cover the market maker's worst-case loss, if any. */
  default BigDecimal maxLoss() {
    return BigDecimalOptions.ZERO_MONEY;
  }
}
