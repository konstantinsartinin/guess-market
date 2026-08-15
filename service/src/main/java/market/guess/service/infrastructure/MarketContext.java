package market.guess.service.infrastructure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Instant;
import market.guess.service.infrastructure.adapter.InstantTypeAdapter;
import market.guess.service.infrastructure.repository.EventRepository;
import market.guess.service.infrastructure.repository.UserRepository;

public final class MarketContext {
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

  public void save() {
    var path = Paths.get("test-file.json");

    try {
      if (path.getParent() != null) Files.createDirectories(path.getParent());
      Files.writeString(path, GSON.toJson(events), StandardCharsets.UTF_8);
    } catch (IOException e) {

    }
  }

  public void load() {}
}
