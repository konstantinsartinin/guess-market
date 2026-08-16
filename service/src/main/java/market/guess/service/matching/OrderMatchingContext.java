package market.guess.service.matching;

import java.util.List;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.domain.User;

public interface OrderMatchingContext {
  List<Trade> submitOrder(User user, Event event, Market market, int quantity);

  boolean cancelOrder();
}
