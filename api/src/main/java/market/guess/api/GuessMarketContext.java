package market.guess.api;

import java.math.BigDecimal;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.market.PurchaseReceiptDTO;

public interface GuessMarketContext {
  default Result<PurchaseReceiptDTO> placeOrder(
      String userName, String eventKey, String optionKey, BigDecimal price, long quantity) {
    return placeOrder(userName, eventKey, optionKey, "BUY", price, quantity);
  }

  Result<PurchaseReceiptDTO> placeOrder(
      String userName,
      String eventKey,
      String optionKey,
      String side,
      BigDecimal price,
      long quantity);

  Result<EventDetailDTO> settleEvent(String userName, String eventKey, String winningOptionKey);
}
