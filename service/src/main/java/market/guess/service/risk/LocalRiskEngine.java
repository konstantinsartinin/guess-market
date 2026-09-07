package market.guess.service.risk;

import java.math.BigDecimal;
import java.util.List;
import market.guess.api.Result;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.domain.Event;
import market.guess.service.domain.Order;
import market.guess.service.domain.User;
import market.guess.service.mechanism.OrderBookTradingMechanism;

public final class LocalRiskEngine implements RiskEngine {
  private final EventRepository events;

  public LocalRiskEngine() {
    this(null);
  }

  public LocalRiskEngine(EventRepository events) {
    this.events = events;
  }

  @Override
  public Result<Void> check(User user, Order order) {
    if (user.isBlocked()) {
      return Result.error("Account is blocked.");
    }
    if (order.event().getState() != EventStatus.ACTIVE) {
      return Result.error("Event is not ACTIVE.");
    }
    if (order.quantity() <= 0) {
      return Result.error("Quantity must be positive.");
    }
    var book = order.event().getMechanism() instanceof OrderBookTradingMechanism ob ? ob : null;
    if (book != null) {
      var error = book.priceError(order.price());
      if (error != null) return Result.error(error);
    }

    if ("SELL".equalsIgnoreCase(order.side())) {
      long held = order.event().getSharesHeldBy(user.getName(), order.market().getKey());
      if (book != null) {
        held -=
            book.restingAskQuantity(
                user.getName(), order.event().getMarkets().indexOf(order.market()));
      }
      if (held < order.quantity()) {
        return Result.error(
            "Insufficient shares to sell. You hold "
                + held
                + " available shares, but requested to sell "
                + order.quantity()
                + ".");
      }
    } else {
      BigDecimal unitPrice = order.price() != null ? order.price() : BigDecimal.valueOf(0.50);
      var cost =
          withCommission(order.event(), unitPrice.multiply(BigDecimal.valueOf(order.quantity())))
              .add(reservedCash(user.getName(), order.event()));
      if (user.getLedger().getBalance().compareTo(cost) < 0) {
        return Result.error("Insufficient balance.");
      }
    }
    return Result.ok();
  }

  private BigDecimal reservedCash(String userName, Event current) {
    Iterable<Event> scope = events != null ? events.getAll() : List.of(current);
    var total = BigDecimal.ZERO;
    for (var event : scope) {
      if (event.getState() == EventStatus.ACTIVE
          && event.getMechanism() instanceof OrderBookTradingMechanism ob) {
        total = total.add(withCommission(event, ob.restingBidValue(userName)));
      }
    }
    return total;
  }

  private static BigDecimal withCommission(Event event, BigDecimal value) {
    if (event.getCommissionTiming() != CommissionTiming.ON_PURCHASE) return value;
    return value.add(
        value
            .multiply(BigDecimal.valueOf(event.getCommissionPercent()))
            .divide(BigDecimal.valueOf(100)));
  }
}
