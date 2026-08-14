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
import market.guess.service.infrastructure.provider.Loader;
import market.guess.service.repository.EventRepository;
import market.guess.service.repository.UserRepository;

public final class LocalGuessMarketContext implements GuessMarketContext {
  private final EventRepository eventRepository;
  private final UserRepository userRepository;

  private final TradingOperation tradingOperation;

  private final Loader provider;

  public LocalGuessMarketContext(
      Loader provider,
      EventRepository eventRepository,
      UserRepository userRepository,
      TradingOperation tradingOperation) {
    super();
    this.provider = provider;
    this.eventRepository = eventRepository;
    this.userRepository = userRepository;
    this.tradingOperation = tradingOperation;
  }

  @Override
  public LoadResultDTO loadEvents(Path path) {
    return provider.load(path);
  }

  @Override
  public List<EventSummaryDTO> listEvents() {
    return eventRepository.getAll().stream().map(Event::toEventSummary).toList();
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
    var optional = eventRepository.get(eventKey);

    var userOptional = userRepository.get(userName);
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
    throw new UnsupportedOperationException("Unimplemented method 'saveState'");
  }

  @Override
  public LoadResultDTO restoreState(Path path) {
    throw new UnsupportedOperationException("Unimplemented method 'restoreState'");
  }
}
