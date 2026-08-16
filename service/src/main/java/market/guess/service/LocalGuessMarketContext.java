package market.guess.service;

import market.guess.api.GuessMarketContext;
import market.guess.api.PurchaseReceiptDTO;
import market.guess.api.Result;
import market.guess.api.TradeRowDTO;
import market.guess.model.event.EventDetailDTO;
import market.guess.service.infrastructure.MarketContext;
import market.guess.service.matching.OrderMatchingContext;

public final class LocalGuessMarketContext implements GuessMarketContext {
  private final OrderMatchingContext orderMatching;
  private final MarketContext context;

  public LocalGuessMarketContext(MarketContext context, OrderMatchingContext orderMatching) {
    super();
    this.context = context;
    this.orderMatching = orderMatching;
  }

  @Override
  public Result<PurchaseReceiptDTO> buyShares(
      String userName, String eventKey, String optionKey, int quantity) {
    var optional = context.getEvents().get(eventKey);

    var userOptional = context.getUsers().get(userName);
    if (optional.isEmpty() || userOptional.isEmpty())
      return Result.error("Unable to find user/event.");

    var event = optional.get();
    var user = userOptional.get();
    var option = event.getOption(optionKey);

    var trades = orderMatching.submitOrder(user, event, option, quantity);
    return Result.ok(
        new PurchaseReceiptDTO(
            trades.stream()
                .map(
                    t ->
                        new TradeRowDTO(
                            t.at().toString(),
                            t.userName(),
                            t.optionName(),
                            String.valueOf(t.quantity()),
                            t.totalPaid().toPlainString()))
                .toList(),
            event.toMarketState()));
  }

  @Override
  public Result<EventDetailDTO> settleEvent(
      String userName, String eventKey, String winningOptionKey) {
    var optional = context.getEvents().get(eventKey);

    if (optional.isEmpty()) return Result.error("Unknown event.");

    var event = optional.get();
    if (event.canSettle(userName)) {

      var payout = event.getPayout();

      return Result.ok(
          new EventDetailDTO(
              event.toEventSummary(), event.toMarketState(), event.getHistory(), ""));
    }

    return Result.error("Couldn't settle event.");
  }
}
