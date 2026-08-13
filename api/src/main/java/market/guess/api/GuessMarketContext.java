package market.guess.api;

import java.nio.file.Path;
import java.util.List;
import market.guess.exception.GuessMarketException;

public interface GuessMarketContext {
  LoadResultDTO loadEvents(Path path);

  List<EventSummaryDTO> listEvents();

  boolean isLoaded();

  EventDetailDTO getEvent(String eventKey);

  PurchaseReceiptDTO buyShares(String userName, String eventKey, String optionKey, long quantity)
      throws GuessMarketException;

  EventDetailDTO closeEvent(String userName, String eventKey, String winningOptionKey)
      throws GuessMarketException;

  AccountDTO account(String userName);

  void saveState(Path path) throws GuessMarketException;

  LoadResultDTO restoreState(Path path);
}
