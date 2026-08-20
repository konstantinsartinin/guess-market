package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import market.guess.model.event.MechanismType;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;

/**
 * TradingMechanism is a sealed interface, so Gson can't tell which implementation to build from the
 * JSON alone; this tags the JSON with a type discriminator and dispatches on it.
 */
public final class TradingMechanismAdapter
    implements JsonSerializer<TradingMechanism>, JsonDeserializer<TradingMechanism> {
  static final String TYPE_FIELD = "mechanismType";

  @Override
  public JsonElement serialize(
      TradingMechanism src, Type typeOfSrc, JsonSerializationContext context) {
    var json = context.serialize(src, src.getClass()).getAsJsonObject();
    json.addProperty(TYPE_FIELD, src.getType().name());
    return json;
  }

  @Override
  public TradingMechanism deserialize(
      JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    var type = MechanismType.valueOf(obj.get(TYPE_FIELD).getAsString());

    return switch (type) {
      case LMSR -> context.deserialize(obj, LmsrTradingMechanism.class);
      case ORDER_BOOK -> context.deserialize(obj, OrderBookTradingMechanism.class);
    };
  }
}
