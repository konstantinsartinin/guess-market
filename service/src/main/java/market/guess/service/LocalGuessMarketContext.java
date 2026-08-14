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
import market.guess.service.repository.EventRepository;

public final class LocalGuessMarketContext implements GuessMarketContext {
  private final EventRepository eventRepository;

  public LocalGuessMarketContext(EventRepository eventRepository) {
    super();
    this.eventRepository = eventRepository;
  }

  @Override
  public LoadResultDTO loadEvents(Path path) {
    throw new UnsupportedOperationException("Unimplemented method 'loadEvents'");
  }

  @Override
  public List<EventSummaryDTO> listEvents() {
    return eventRepository.getAllEvents().stream().map(Event::toEventSummary).toList();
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
      String userName, String eventKey, String optionKey, long quantity)
      throws GuessMarketException {
    throw new UnsupportedOperationException("Unimplemented method 'buyShares'");
  }

  @Override
  public EventDetailDTO closeEvent(String userName, String eventKey, String winningOptionKey)
      throws GuessMarketException {
    throw new UnsupportedOperationException("Unimplemented method 'closeEvent'");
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
