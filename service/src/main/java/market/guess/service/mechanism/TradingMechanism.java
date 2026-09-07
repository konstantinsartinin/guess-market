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

  default List<Trade> placeOrder(
      Event event,
      Market market,
      String user,
      String side,
      Instant at,
      long quantity,
      BigDecimal price) {
    return buy(event, market, at, quantity);
  }

  BigDecimal[] prices();

  default BigDecimal maxLoss() {
    return BigDecimalOptions.ZERO_MONEY;
  }

  boolean cancel();
}
