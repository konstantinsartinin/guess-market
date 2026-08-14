package market.guess.service.repository;

import java.util.List;
import market.guess.service.domain.Event;

public interface EventRepository {
  Event getEvent(String id);

  List<Event> getAllEvents();

  void addEvent(Event event);
}
