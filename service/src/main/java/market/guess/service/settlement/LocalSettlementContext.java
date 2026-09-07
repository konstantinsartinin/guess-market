package market.guess.service.settlement;

import java.math.BigDecimal;
import java.util.TreeSet;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.model.ledger.LedgerType;
import market.guess.service.domain.Event;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.ledger.LedgerContext;
import market.guess.service.mechanism.OrderBookTradingMechanism;

public final class LocalSettlementContext implements SettlementContext {
  private final LedgerContext ledger;

  public LocalSettlementContext(LedgerContext ledger) {
    this.ledger = ledger;
  }

  @Override
  public BigDecimal settle(Event event, String winningOptionKey) {
    event.setWinningOptionKey(winningOptionKey);

    var chargeCommission = event.getCommissionTiming() == CommissionTiming.ON_CLOSE;
    var rate = BigDecimal.valueOf(event.getCommissionPercent()).divide(BigDecimal.valueOf(100));
    var winningOption = event.getOption(winningOptionKey);

    var book = event.getMechanism() instanceof OrderBookTradingMechanism ob ? ob : null;
    if (book != null) {
      book.cancelAll();
    }
    var perShare = BigDecimal.valueOf(book != null ? book.getD() : 1);
    var marketMaker = event.getMarketMaker();
    boolean hasMarketMaker = marketMaker != null && !marketMaker.isBlank();
    boolean feesToMarketMaker = hasMarketMaker;

    // Pay what each user still holds, not what they ever bought: resold shares were paid for
    // by someone else, and the market maker's minted shares never appear as a purchase.
    var holders = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
    if (hasMarketMaker) holders.add(marketMaker);
    for (var trade : event.getTrades()) {
      if (trade.buyerUserName() != null && !trade.buyerUserName().isBlank()) {
        holders.add(trade.buyerUserName());
      }
      if (trade.sellerUserName() != null && !trade.sellerUserName().isBlank()) {
        holders.add(trade.sellerUserName());
      }
    }

    var totalPayout = BigDecimalOptions.ZERO_MONEY;
    for (var holder : holders) {
      long shares = event.getSharesHeldBy(holder, winningOption.getKey());
      if (shares <= 0) continue;

      var gross = BigDecimalOptions.toMoney(perShare.multiply(BigDecimal.valueOf(shares)));
      var commission =
          chargeCommission
              ? BigDecimalOptions.toMoney(gross.multiply(rate))
              : BigDecimalOptions.ZERO_MONEY;
      var net = gross.subtract(commission);

      ledger.credit(holder, LedgerType.PAYOUT, net, "Payout: " + winningOption.getName());
      event.addCashFlow(holder, net);
      ledger.debit(
          event.getLedger(),
          LedgerType.PAYOUT,
          feesToMarketMaker ? gross : net,
          "Payout: " + winningOption.getName());
      if (feesToMarketMaker && commission.signum() > 0) {
        ledger.credit(
            marketMaker,
            LedgerType.COMMISSION,
            commission,
            "Commission: " + winningOption.getName());
        event.addCashFlow(marketMaker, commission);
      }
      event.addSettlementCommission(commission);
      totalPayout = totalPayout.add(net);
    }

    // LMSR: whatever the subsidy didn't lose goes back to the market maker who paid it.
    var leftover = event.getLedger().getBalance();
    if (book == null && hasMarketMaker && leftover.signum() > 0) {
      ledger.debit(event.getLedger(), LedgerType.REFUND, leftover, "Unused subsidy returned");
      ledger.credit(marketMaker, LedgerType.REFUND, leftover, "Unused subsidy: " + event.getName());
      event.addCashFlow(marketMaker, leftover);
    }

    event.setState(EventStatus.SETTLED);
    return totalPayout;
  }
}
