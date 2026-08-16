package market.guess.api;

import java.nio.file.Path;

public interface GuessMarketContext {
  Result<PurchaseReceiptDTO> buyShares(
      String userName, String eventKey, String optionKey, int quantity);

  Result<EventDetailDTO> closeEvent(String userName, String eventKey, String winningOptionKey);

  Result<AccountDTO> account(String userName);

  Result<Void> saveState(Path path);

  Result<LoadResultDTO> restoreState(Path path);
}
