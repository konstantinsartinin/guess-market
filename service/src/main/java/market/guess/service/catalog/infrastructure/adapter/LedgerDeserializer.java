package market.guess.service.catalog.infrastructure.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.ledger.Ledger;
import market.guess.service.ledger.LedgerEntry;

/** Rebuilds a Ledger through its constructor and public record() method, avoiding reflection on its final fields. */
public final class LedgerDeserializer implements JsonDeserializer<Ledger> {
  @Override
  public Ledger deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    var obj = json.getAsJsonObject();
    var ledger = new Ledger(obj.get("owner").getAsString(), BigDecimalOptions.ZERO_MONEY);

    List<LedgerEntry> entries =
        context.deserialize(obj.get("entries"), new TypeToken<List<LedgerEntry>>() {}.getType());
    entries.forEach(ledger::record);

    return ledger;
  }
}
