package market.guess.service.catalog.infrastructure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import market.guess.exception.GuessMarketException;
import market.guess.service.catalog.infrastructure.adapter.InstantTypeAdapter;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.domain.Event;
import market.guess.service.domain.User;

public final class MarketContext {
  record Wrapper(List<Event> events, List<User> users) {}

  private final EventRepository events;
  private final UserRepository users;

  private static final Gson GSON =
      new GsonBuilder()
          .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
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

  public void save() throws GuessMarketException {
    var path = Paths.get("test-file.json");

    try {
      if (path.getParent() != null) Files.createDirectories(path.getParent());
      Files.writeString(
          path, GSON.toJson(new Wrapper(events.getAll(), users.getAll())), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new GuessMarketException("Failed to sove the file.");
    }
  }

  public void load() throws GuessMarketException {
    try {
      var wrapper =
          GSON.fromJson(
              Files.readString(Path.of("test-file.json"), StandardCharsets.UTF_8), Wrapper.class);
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
}
