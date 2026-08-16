package market.guess.service;

import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Settlement;
import market.guess.service.domain.Trade;
import market.guess.service.domain.User;

public final class TradingOperationImpl implements TradingOperation {

  @Override
  public Trade buy(Event event, User user, Market Option, int quantity) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'buy'");
  }

  @Override
  public Settlement settle(Event event, String winningOption) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'settle'");
  }
}
