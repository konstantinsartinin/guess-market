package market.guess.service.catalog.infrastructure.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import market.guess.service.domain.Event;

public final class InMemoryEventRepository implements EventRepository {
  private final List<Event> events = new ArrayList<>();

  @Override
  public Event add(Event element) {
    events.add(element);
    return element;
  }

  @Override
  public Optional<Event> get(String id) {
    return events.stream().filter(event -> event.getEventKey().equalsIgnoreCase(id)).findFirst();
  }

  @Override
  public List<Event> getAll() {
    return Collections.unmodifiableList(events);
  }

  @Override
  public void clear() {
    events.clear();
  }
}
