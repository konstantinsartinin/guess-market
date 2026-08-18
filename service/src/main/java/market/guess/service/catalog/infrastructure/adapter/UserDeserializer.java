package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import market.guess.service.domain.User;
import market.guess.service.ledger.Ledger;

/** Rebuilds a User through its constructor instead of Gson's default reflective field-setting, since its fields are final. */
public final class UserDeserializer implements JsonDeserializer<User> {
  @Override
  public User deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    Ledger account = context.deserialize(obj.get("account"), Ledger.class);
    return new User(obj.get("name").getAsString(), account);
  }
}
