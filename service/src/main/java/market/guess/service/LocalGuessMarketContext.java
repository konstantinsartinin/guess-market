package market.guess.service;

import java.math.BigDecimal;
import java.time.Instant;
import market.guess.api.GuessMarketContext;
import market.guess.api.Result;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.market.PurchaseReceiptDTO;
import market.guess.model.market.TradeRowDTO;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.domain.Order;
import market.guess.service.fulfillment.FulfillmentContext;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.helpers.InstantOptions;
import market.guess.service.matching.MatchingEngine;
import market.guess.service.risk.RiskEngine;
import market.guess.service.settlement.SettlementContext;

public final class LocalGuessMarketContext implements GuessMarketContext {
  private final MarketContext context;
  private final RiskEngine risk;
  private final MatchingEngine matching;
  private final FulfillmentContext fulfillment;
  private final SettlementContext settlement;

  public LocalGuessMarketContext(
      MarketContext context,
      RiskEngine risk,
      MatchingEngine matching,
      FulfillmentContext fulfillment,
      SettlementContext settlement) {
    super();
    this.context = context;
    this.risk = risk;
    this.matching = matching;
    this.fulfillment = fulfillment;
    this.settlement = settlement;
  }

  @Override
  public Result<PurchaseReceiptDTO> placeOrder(
      String userName, String eventKey, String optionKey, BigDecimal price, long quantity) {
    var optional = context.getEvents().get(eventKey);

    var userOptional = context.getUsers().get(userName);
    if (optional.isEmpty() || userOptional.isEmpty())
      return Result.error("Unable to find user/event.");

    var event = optional.get();
    var user = userOptional.get();
    var option = event.getOption(optionKey);
    var order = new Order(Instant.now(), event, option, price, quantity);

    var riskResult = risk.check(user, order);
    if (!riskResult.isSuccess()) return Result.error(riskResult.getMessage());

    var rawTrades = matching.match(order);
    var trades = fulfillment.fulfill(user, order, rawTrades);

    var totalSharesCost =
        trades.stream()
            .map(t -> t.sharesCost())
            .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);
    var totalCommission =
        trades.stream()
            .map(t -> t.commission())
            .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);
    var totalPaid =
        trades.stream()
            .map(t -> t.totalPaid())
            .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);

    return Result.ok(
        new PurchaseReceiptDTO(
            trades.stream()
                .map(
                    t ->
                        new TradeRowDTO(
                            InstantOptions.humanize(t.at()),
                            t.buyerUserName(),
                            t.marketName(),
                            String.valueOf(t.quantity()),
                            t.sharesCost().toPlainString()))
                .toList(),
            totalSharesCost.toPlainString(),
            totalCommission.toPlainString(),
            totalPaid.toPlainString(),
            event.toMarketState()));
  }

  @Override
  public Result<EventDetailDTO> settleEvent(
      String userName, String eventKey, String winningOptionKey) {
    var optional = context.getEvents().get(eventKey);

    if (optional.isEmpty()) return Result.error("Unknown event.");

    var event = optional.get();
    if (event.canSettle(userName)) {
      settlement.settle(event, winningOptionKey);

      return Result.ok(
          new EventDetailDTO(
              event.toEventSummary(),
              event.toMarketState(),
              event.getHistory(),
              event.getWinningOptionName()));
    }

    return Result.error("Couldn't settle event.");
  }
}
