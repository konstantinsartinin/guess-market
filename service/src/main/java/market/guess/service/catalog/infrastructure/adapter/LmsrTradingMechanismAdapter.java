package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.time.Clock;
import market.guess.service.mechanism.LmsrTradingMechanism;

/**
 * Rebuilds an LmsrTradingMechanism through its constructor, avoiding reflection on its final
 * fields. The clock is a placeholder here; MarketContext reattaches the live one after load.
 *
 * <p>Also writes the type discriminator {@link TradingMechanismAdapter} reads, since Gson prefers
 * a type adapter registered for an object's runtime type over one registered for its declared
 * (interface) type, so the interface-level adapter never gets a chance to add it here.
 */
public final class LmsrTradingMechanismAdapter
    implements JsonSerializer<LmsrTradingMechanism>, JsonDeserializer<LmsrTradingMechanism> {
  @Override
  public JsonElement serialize(
      LmsrTradingMechanism src, Type typeOfSrc, JsonSerializationContext context) {
    var json = new JsonObject();
    json.addProperty(TradingMechanismAdapter.TYPE_FIELD, src.getType().name());
    json.addProperty("liquidity", src.getLiquidity());
    json.add("q", context.serialize(src.getQuantities()));
    return json;
  }

  @Override
  public LmsrTradingMechanism deserialize(
      JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    var q = context.<int[]>deserialize(obj.get("q"), int[].class);
    return new LmsrTradingMechanism(obj.get("liquidity").getAsInt(), q, Clock.systemUTC());
  }
}
