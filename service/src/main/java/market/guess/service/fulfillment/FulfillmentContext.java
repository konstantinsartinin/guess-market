package market.guess.service.fulfillment;

import java.util.List;
import market.guess.service.domain.Order;
import market.guess.service.domain.Trade;
import market.guess.service.domain.User;

public interface FulfillmentContext {
  List<Trade> fulfill(User user, Order order, List<Trade> rawTrades);
}
