package market.guess.engine;

import java.math.BigDecimal;

public interface TradingMechanism {
  BigDecimal initialCost();

  void onOpen();

  void submit();

  void marketState();

  void settle();
}
