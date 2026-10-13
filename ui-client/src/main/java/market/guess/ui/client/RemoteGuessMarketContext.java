package market.guess.ui.client;

import java.math.BigDecimal;
import market.guess.api.GuessMarketContext;
import market.guess.api.Result;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.market.PurchaseReceiptDTO;
import okhttp3.FormBody;

public final class RemoteGuessMarketContext implements GuessMarketContext {
  private final ServerClient client;

  public RemoteGuessMarketContext(ServerClient client) {
    this.client = client;
  }

  @Override
  public Result<PurchaseReceiptDTO> placeOrder(
      String userName,
      String eventKey,
      String optionKey,
      String side,
      BigDecimal price,
      long quantity) {
    var name = client.eventName(eventKey);
    if (name == null) {
      return Result.error("Event not found");
    }
    var form =
        new FormBody.Builder()
            .add("event", name)
            .add("option", optionKey)
            .add("side", side)
            .add("price", price.toPlainString())
            .add("quantity", Long.toString(quantity))
            .build();
    Result<PurchaseReceiptDTO> res = client.post(PurchaseReceiptDTO.class, form, "orders");
    client.pull();
    return res;
  }

  @Override
  public Result<EventDetailDTO> settleEvent(
      String userName, String eventKey, String winningOptionKey) {
    var name = client.eventName(eventKey);
    if (name == null) {
      return Result.error("Event not found");
    }
    var form = new FormBody.Builder().add("option", winningOptionKey).build();
    Result<EventDetailDTO> res =
        client.post(EventDetailDTO.class, form, "events", name, "resolve");
    client.pull();
    return res;
  }
}
