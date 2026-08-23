package market.guess.api;

import java.math.BigDecimal;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.market.PurchaseReceiptDTO;

public interface GuessMarketContext {
  Result<PurchaseReceiptDTO> placeOrder(
      String userName, String eventKey, String optionKey, BigDecimal price, long quantity);

  Result<EventDetailDTO> settleEvent(String userName, String eventKey, String winningOptionKey);
}
