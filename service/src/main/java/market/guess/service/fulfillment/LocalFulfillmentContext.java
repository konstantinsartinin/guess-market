package market.guess.service.fulfillment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.ledger.LedgerType;
import market.guess.service.domain.Order;
import market.guess.service.domain.Trade;
import market.guess.service.domain.User;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.ledger.LedgerContext;

public final class LocalFulfillmentContext implements FulfillmentContext {
  private final LedgerContext ledger;

  public LocalFulfillmentContext(LedgerContext ledger) {
    this.ledger = ledger;
  }

  @Override
  public List<Trade> fulfill(User user, Order order, List<Trade> rawTrades) {
    var event = order.event();
    var chargeNow = event.getCommissionTiming() == CommissionTiming.ON_PURCHASE;
    var rate = BigDecimal.valueOf(event.getCommissionPercent()).divide(BigDecimal.valueOf(100));

    var recorded = new ArrayList<Trade>();
    for (var raw : rawTrades) {
      var commission =
          chargeNow
              ? BigDecimalOptions.toMoney(raw.sharesCost().multiply(rate))
              : BigDecimalOptions.ZERO_MONEY;
      var trade =
          event.recordTrade(
              order.at(),
              user.getName(),
              order.market(),
              raw.quantity(),
              raw.sharesCost(),
              commission);
      ledger.debit(
          user.getName(),
          LedgerType.PURCHASE,
          trade.totalPaid(),
          "Purchase: " + order.market().getName());
      ledger.credit(
          event.getLedger(),
          LedgerType.PURCHASE,
          trade.totalPaid(),
          "Purchase: " + order.market().getName());
      order.market().addVolume(trade.quantity());
      recorded.add(trade);
    }
    return recorded;
  }
}
