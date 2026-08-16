package market.guess.service;

import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Settlement;
import market.guess.service.domain.Trade;
import market.guess.service.domain.User;

public interface TradingOperation {
  Trade buy(Event event, User user, Market Option, int quantity);

  Settlement settle(Event event, String winningOption);
}
