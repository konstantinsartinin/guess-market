package market.guess.service;

import java.nio.file.Path;
import java.util.List;
import market.guess.api.AccountDTO;
import market.guess.api.EventDetailDTO;
import market.guess.api.GuessMarketContext;
import market.guess.api.LoadResultDTO;
import market.guess.api.ProblemDTO;
import market.guess.api.PurchaseReceiptDTO;
import market.guess.api.Result;
import market.guess.service.infrastructure.MarketContext;

public final class LocalGuessMarketContext implements GuessMarketContext {

  private final TradingOperation tradingOperation;
  private final MarketContext context;

  public LocalGuessMarketContext(MarketContext context, TradingOperation tradingOperation) {
    super();
    this.context = context;
    this.tradingOperation = tradingOperation;
  }

  @Override
  public Result<PurchaseReceiptDTO> buyShares(
      String userName, String eventKey, String optionKey, int quantity) {
    var optional = context.getEvents().get(eventKey);

    var userOptional = context.getUsers().get(userName);
    if (optional.isEmpty() || userOptional.isEmpty()) Result.error("Unable to find user/event.");

    var event = optional.get();
    var user = userOptional.get();
    var option = event.getOption(optionKey);
    var trade = tradingOperation.buy(event, user, option, quantity);
    return Result.ok(new PurchaseReceiptDTO());
  }

  @Override
  public Result<EventDetailDTO> closeEvent(
      String userName, String eventKey, String winningOptionKey) {
    throw new UnsupportedOperationException("Unimplemented method 'account'");
  }

  @Override
  public Result<AccountDTO> account(String userName) {
    throw new UnsupportedOperationException("Unimplemented method 'account'");
  }

  @Override
  public Result<Void> saveState(Path path) {
    context.save();
    return Result.ok();
  }

  @Override
  public Result<LoadResultDTO> restoreState(Path path) {

    try {
      context.load();
    } catch (Exception e) {
      return Result.error(
          "Failed to load.",
          LoadResultDTO.failure(path.toString(), List.of(new ProblemDTO("", e.getMessage(), ""))));
    }
    return Result.ok(LoadResultDTO.success(path.toString(), context.getEvents().getAll().size()));
  }
}
