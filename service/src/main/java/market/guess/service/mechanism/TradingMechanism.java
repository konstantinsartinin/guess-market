package market.guess.service.mechanism;

import java.math.BigDecimal;
import market.guess.api.MechanismType;
import market.guess.service.domain.Trade;

public sealed interface TradingMechanism permits LmsrTradingMechanism, OrderBookTradingMechanism {

  MechanismType getType();

  BigDecimal openingCost();

  Trade buy(int optionIndex, int quantity);

  BigDecimal[] prices();
}
