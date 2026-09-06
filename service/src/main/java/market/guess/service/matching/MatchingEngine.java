package market.guess.service.matching;

import java.util.List;
import market.guess.service.domain.Order;
import market.guess.service.domain.Trade;

public interface MatchingEngine {
  List<Trade> match(Order order);

  boolean cancelOrder(Order order);
}
