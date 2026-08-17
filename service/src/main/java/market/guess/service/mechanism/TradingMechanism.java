package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.util.List;
import market.guess.api.MechanismType;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;

public sealed interface TradingMechanism permits LmsrTradingMechanism, OrderBookTradingMechanism {

  MechanismType getType();

  List<Trade> buy(Event event, Market market, long quantity);

  BigDecimal[] prices();
}
