package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.ledger.Ledger;
import market.guess.service.mechanism.TradingMechanism;

/**
 * Rebuilds an Event through its constructor instead of Gson's default reflective field-setting,
 * since Event's fields are final and reflective mutation of final fields is being phased out.
 */
public final class EventDeserializer implements JsonDeserializer<Event> {
  @Override
  public Event deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    Ledger ledger = context.deserialize(obj.get("ledger"), Ledger.class);
    List<Market> markets =
        context.deserialize(obj.get("markets"), new TypeToken<List<Market>>() {}.getType());
    List<Trade> trades =
        context.deserialize(obj.get("trades"), new TypeToken<List<Trade>>() {}.getType());
    var winningOptionKey = obj.get("winningOptionKey");

    return new Event(
        obj.get("eventKey").getAsString(),
        obj.get("displayId").getAsInt(),
        obj.get("name").getAsString(),
        obj.get("description").getAsString(),
        obj.get("commissionPercent").getAsInt(),
        context.deserialize(obj.get("commissionTiming"), CommissionTiming.class),
        context.deserialize(obj.get("mechanism"), TradingMechanism.class),
        markets,
        obj.get("marketMaker").getAsString(),
        ledger,
        obj.get("runningId").getAsInt(),
        trades,
        context.deserialize(obj.get("state"), EventStatus.class),
        winningOptionKey == null || winningOptionKey.isJsonNull()
            ? null
            : winningOptionKey.getAsString(),
        obj.get("settlementCommission").getAsBigDecimal());
  }
}
