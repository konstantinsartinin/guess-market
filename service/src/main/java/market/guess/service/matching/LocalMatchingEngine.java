package market.guess.service.matching;

import java.time.Clock;
import java.util.List;
import market.guess.service.domain.Order;
import market.guess.service.domain.Trade;

public final class LocalMatchingEngine implements MatchingEngine {
  private final Clock clock;

  public LocalMatchingEngine(Clock clock) {
    super();
    this.clock = clock;
  }

  @Override
  public List<Trade> match(Order order) {
    var mechanism = order.event().getMechanism();
    return mechanism.buy(order.event(), order.market(), clock.instant(), order.quantity());
  }

  @Override
  public boolean cancelOrder() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'cancelOrder'");
  }
}
