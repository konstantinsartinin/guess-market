package market.guess.service.infrastructure.mapper;

import market.guess.service.domain.Event;
import market.guess.service.model.v1.GMEvent;

public final class EventMapperV1 implements Mapper<Event, GMEvent> {

  @Override
  public Event toDomain(GMEvent source) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'toDomain'");
  }
}
