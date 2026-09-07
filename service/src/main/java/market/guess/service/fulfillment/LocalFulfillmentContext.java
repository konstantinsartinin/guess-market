package market.guess.service.fulfillment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.MechanismType;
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
    boolean isLmsr = event.getMechanism().getType() == MechanismType.LMSR;
    boolean isSell = "SELL".equalsIgnoreCase(order.side());
    var marketMaker = event.getMarketMaker();
    boolean feesToMarketMaker = !isLmsr && marketMaker != null && !marketMaker.isBlank();

    var recorded = new ArrayList<Trade>();
    for (var raw : rawTrades) {
      var market = event.getOption(raw.marketKey());
      boolean merge = !isLmsr && isSell && raw.buyerUserName() == null;
      String buyer =
          merge ? null : raw.buyerUserName() != null ? raw.buyerUserName() : user.getName();
      String seller = raw.sellerUserName();
      var commission =
          chargeNow && !merge
              ? BigDecimalOptions.toMoney(raw.sharesCost().multiply(rate))
              : BigDecimalOptions.ZERO_MONEY;

      var trade =
          event.recordTrade(
              order.at(), buyer, market, raw.quantity(), raw.sharesCost(), commission, seller);

      if (isLmsr && isSell) {
        ledger.debit(
            event.getLedger(),
            LedgerType.PAYOUT,
            trade.sharesCost(),
            "Refund: " + market.getName());
        ledger.credit(
            user.getName(), LedgerType.PAYOUT, trade.sharesCost(), "Sale: " + market.getName());
        event.addCashFlow(user.getName(), trade.sharesCost());
        market.addVolume(-trade.quantity());
      } else if (merge) {
        ledger.debit(
            event.getLedger(), LedgerType.PAYOUT, trade.sharesCost(), "Merge: " + market.getName());
        ledger.credit(seller, LedgerType.PAYOUT, trade.sharesCost(), "Merge: " + market.getName());
        event.addCashFlow(seller, trade.sharesCost());
      } else {
        ledger.debit(
            buyer, LedgerType.PURCHASE, trade.totalPaid(), "Purchase: " + market.getName());
        event.addCashFlow(buyer, trade.totalPaid().negate());

        if (seller != null && !seller.isBlank()) {
          ledger.credit(seller, LedgerType.PAYOUT, trade.sharesCost(), "Sale: " + market.getName());
          event.addCashFlow(seller, trade.sharesCost());
        } else {
          ledger.credit(
              event.getLedger(),
              LedgerType.PURCHASE,
              trade.sharesCost(),
              "Purchase: " + market.getName());
        }

        if (commission.signum() > 0) {
          if (feesToMarketMaker) {
            ledger.credit(
                marketMaker, LedgerType.COMMISSION, commission, "Commission: " + market.getName());
            event.addCashFlow(marketMaker, commission);
          } else {
            ledger.credit(
                event.getLedger(),
                LedgerType.COMMISSION,
                commission,
                "Commission: " + market.getName());
          }
        }

        market.addVolume(trade.quantity());
      }
      recorded.add(trade);
    }
    return recorded;
  }
}
