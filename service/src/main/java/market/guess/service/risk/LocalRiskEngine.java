package market.guess.service.risk;

import java.math.BigDecimal;
import market.guess.api.Result;
import market.guess.service.domain.Order;
import market.guess.service.domain.User;

public final class LocalRiskEngine implements RiskEngine {

  @Override
  public Result<Void> check(User user, Order order) {
    var cost = order.price().multiply(BigDecimal.valueOf(order.quantity()));
    if (user.getLedger().getBalance().compareTo(cost) < 0) {
      return Result.error("Insufficient balance.");
    }
    return Result.ok();
  }
}
