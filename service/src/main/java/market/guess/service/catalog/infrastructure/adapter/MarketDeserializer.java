package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import market.guess.service.domain.Market;

/** Rebuilds a Market through its constructor and public mutator, avoiding reflection on its final fields. */
public final class MarketDeserializer implements JsonDeserializer<Market> {
  @Override
  public Market deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    var market = new Market(obj.get("key").getAsString(), obj.get("name").getAsString());
    market.addVolume(obj.get("volume").getAsLong());
    return market;
  }
}
