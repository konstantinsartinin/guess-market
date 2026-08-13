package market.guess.service.mechanism;

import java.math.BigDecimal;
import market.guess.api.MechanismType;

public interface TradingMechanism {

  MechanismType type();

  BigDecimal openingCost(int optionCount);

  BigDecimal costOfBuying(long[] q, int optionIndex, long quantity);

  double[] prices(long[] q);
}
