package market.guess.service.risk;

import market.guess.api.Result;
import market.guess.service.domain.Order;
import market.guess.service.domain.User;

public interface RiskEngine {
  Result<Void> check(User user, Order order);
}
