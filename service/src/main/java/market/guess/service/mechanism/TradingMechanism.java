package market.guess.service.mechanism;

import java.math.BigDecimal;
import market.guess.api.MechanismType;

public sealed interface TradingMechanism permits LmsrTradingMechanism, OrderBookTradingMechanism {

  MechanismType getType();

  BigDecimal openingCost();

  TradeExecution buy(int optionIndex, int quantity);

  BigDecimal[] prices();
}
