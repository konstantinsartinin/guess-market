package market.guess.service.catalog.infrastructure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import market.guess.exception.GuessMarketException;
import market.guess.service.catalog.infrastructure.adapter.EventDeserializer;
import market.guess.service.catalog.infrastructure.adapter.InstantTypeAdapter;
import market.guess.service.catalog.infrastructure.adapter.LedgerDeserializer;
import market.guess.service.catalog.infrastructure.adapter.LmsrTradingMechanismAdapter;
import market.guess.service.catalog.infrastructure.adapter.MarketDeserializer;
import market.guess.service.catalog.infrastructure.adapter.TradingMechanismAdapter;
import market.guess.service.catalog.infrastructure.adapter.UserDeserializer;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.User;
import market.guess.service.ledger.Ledger;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;

public final class MarketContext {
  record Wrapper(List<Event> events, List<User> users) {}

  private final EventRepository events;
  private final UserRepository users;

  private static final Gson GSON =
      new GsonBuilder()
          .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
          .registerTypeAdapter(Event.class, new EventDeserializer())
          .registerTypeAdapter(Market.class, new MarketDeserializer())
          .registerTypeAdapter(Ledger.class, new LedgerDeserializer())
          .registerTypeAdapter(TradingMechanism.class, new TradingMechanismAdapter())
          .registerTypeAdapter(LmsrTradingMechanism.class, new LmsrTradingMechanismAdapter())
          .registerTypeAdapter(User.class, new UserDeserializer())
          .setPrettyPrinting()
          .create();

  public MarketContext(EventRepository events, UserRepository users) {
    this.events = events;
    this.users = users;
  }

  public EventRepository getEvents() {
    return events;
  }

  public UserRepository getUsers() {
    return users;
  }

  public void save(Path path) throws GuessMarketException {
    var target = withJsonExtension(path);

    try {
      if (target.getParent() != null) Files.createDirectories(target.getParent());
      Files.writeString(
          target,
          GSON.toJson(new Wrapper(events.getAll(), users.getAll())),
          StandardCharsets.UTF_8);
    } catch (Exception e) {
      throw new GuessMarketException("Failed to sove the file.");
    }
  }

  public void load(Path path) throws GuessMarketException {
    try {
      var wrapper =
          GSON.fromJson(
              Files.readString(withJsonExtension(path), StandardCharsets.UTF_8), Wrapper.class);
      events.clear();
      users.clear();

      for (var event : wrapper.events()) {
        events.add(event);
      }

      for (var user : wrapper.users()) {
        users.add(user);
      }

    } catch (JsonSyntaxException e) {
      throw new GuessMarketException("The JSON file is malformed.");
    } catch (IOException e) {
      throw new GuessMarketException("Unable the file.");
    }
  }

  private static Path withJsonExtension(Path path) {
    var name = path.getFileName().toString();
    return name.endsWith(".json") ? path : path.resolveSibling(name + ".json");
  }
}
