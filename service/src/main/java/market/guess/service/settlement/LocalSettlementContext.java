package market.guess.service.settlement;

import java.math.BigDecimal;
import java.util.HashMap;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.model.ledger.LedgerType;
import market.guess.service.domain.Event;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.ledger.LedgerContext;

public final class LocalSettlementContext implements SettlementContext {
  private final LedgerContext ledger;

  public LocalSettlementContext(LedgerContext ledger) {
    this.ledger = ledger;
  }

  @Override
  public BigDecimal settle(Event event, String winningOptionKey) {
    event.setWinningOptionKey(winningOptionKey);

    // TODO: abstract the commission charge away
    var chargeCommission = event.getCommissionTiming() == CommissionTiming.ON_CLOSE;
    var rate = BigDecimal.valueOf(event.getCommissionPercent()).divide(BigDecimal.valueOf(100));
    var winningOption = event.getOption(winningOptionKey);

    var sharesByUser = new HashMap<String, Long>();
    for (var trade : event.getTrades()) {
      if (!trade.marketKey().equalsIgnoreCase(winningOptionKey)) continue;
      sharesByUser.merge(trade.buyerUserName(), trade.quantity(), Long::sum);
    }

    var totalPayout = BigDecimalOptions.ZERO_MONEY;
    for (var entry : sharesByUser.entrySet()) {
      var gross = BigDecimalOptions.toMoney(BigDecimal.valueOf(entry.getValue()));
      var commission =
          chargeCommission
              ? BigDecimalOptions.toMoney(gross.multiply(rate))
              : BigDecimalOptions.ZERO_MONEY;
      var net = gross.subtract(commission);

      ledger.credit(entry.getKey(), LedgerType.PAYOUT, net, "Payout: " + winningOption.getName());
      ledger.debit(event.getLedger(), LedgerType.PAYOUT, net, "Payout: " + winningOption.getName());
      event.addSettlementCommission(commission);
      totalPayout = totalPayout.add(net);
    }

    event.setState(EventStatus.SETTLED);
    return totalPayout;
  }
}
