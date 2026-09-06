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
    return mechanism.placeOrder(
        order.event(),
        order.market(),
        order.userName(),
        order.side(),
        clock.instant(),
        order.quantity(),
        order.price());
  }

  @Override
  public boolean cancelOrder(Order order) {
    var mechanism = order.event().getMechanism();
    return mechanism.cancel();
  }
}
