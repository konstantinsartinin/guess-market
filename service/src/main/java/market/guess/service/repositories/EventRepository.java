package market.guess.service.repositories;

import market.guess.service.domain.Event;

public interface EventRepository {
  Event getEvent(String id);
}
