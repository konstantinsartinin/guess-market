package market.guess.api;

import java.math.BigDecimal;
import market.guess.model.event.EventDetailDTO;

public interface GuessMarketContext {
  Result<PurchaseReceiptDTO> placeOrder(
      String userName, String eventKey, String optionKey, BigDecimal price, long quantity);

  Result<EventDetailDTO> settleEvent(String userName, String eventKey, String winningOptionKey);
}
