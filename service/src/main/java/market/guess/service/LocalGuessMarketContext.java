package market.guess.service;

import java.nio.file.Path;
import java.util.List;
import market.guess.api.AccountDTO;
import market.guess.api.EventDetailDTO;
import market.guess.api.EventSummaryDTO;
import market.guess.api.GuessMarketContext;
import market.guess.api.LoadResultDTO;
import market.guess.api.PurchaseReceiptDTO;
import market.guess.exception.GuessMarketException;
import market.guess.service.domain.Event;
import market.guess.service.infrastructure.MarketContext;
import market.guess.service.infrastructure.provider.Loader;

public final class LocalGuessMarketContext implements GuessMarketContext {

  private final TradingOperation tradingOperation;
  private final MarketContext context;
  private final Loader provider;

  public LocalGuessMarketContext(
      Loader provider, MarketContext context, TradingOperation tradingOperation) {
    super();
    this.provider = provider;
    this.context = context;
    this.tradingOperation = tradingOperation;
  }

  @Override
  public LoadResultDTO loadEvents(Path path) {
    return provider.load(path);
  }

  @Override
  public List<EventSummaryDTO> listEvents() {
    return context.getEvents().getAll().stream().map(Event::toEventSummary).toList();
  }

  @Override
  public boolean isLoaded() {
    throw new UnsupportedOperationException("Unimplemented method 'isLoaded'");
  }

  @Override
  public EventDetailDTO getEvent(String eventKey) {
    throw new UnsupportedOperationException("Unimplemented method 'getEvent'");
  }

  @Override
  public PurchaseReceiptDTO buyShares(
      String userName, String eventKey, String optionKey, int quantity)
      throws GuessMarketException {
    var optional = context.getEvents().get(eventKey);

    var userOptional = context.getUsers().get(userName);
    if (optional.isEmpty() || userOptional.isEmpty()) throw new GuessMarketException();

    var event = optional.get();
    var user = userOptional.get();
    var option = event.getOption(optionKey);
    var trade = tradingOperation.buy(event, user, option, quantity);
    return new PurchaseReceiptDTO();
  }

  @Override
  public EventDetailDTO closeEvent(String userName, String eventKey, String winningOptionKey)
      throws GuessMarketException {
    throw new UnsupportedOperationException("Unimplemented method 'account'");
  }

  @Override
  public AccountDTO account(String userName) {
    throw new UnsupportedOperationException("Unimplemented method 'account'");
  }

  @Override
  public void saveState(Path path) throws GuessMarketException {
    context.save();
  }

  @Override
  public LoadResultDTO restoreState(Path path) {
    throw new UnsupportedOperationException("Unimplemented method 'restoreState'");
  }
}
