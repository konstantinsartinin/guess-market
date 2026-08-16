package market.guess.api;

import market.guess.model.event.EventDetailDTO;

public interface GuessMarketContext {
  Result<PurchaseReceiptDTO> buyShares(
      String userName, String eventKey, String optionKey, int quantity);

  Result<EventDetailDTO> settleEvent(String userName, String eventKey, String winningOptionKey);
}
