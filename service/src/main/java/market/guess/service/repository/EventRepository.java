package market.guess.service.repository;

import market.guess.service.domain.Event;

public interface EventRepository {
  Event getEvent(String id);
}
