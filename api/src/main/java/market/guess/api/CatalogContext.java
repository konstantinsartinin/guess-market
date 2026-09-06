package market.guess.api;

import java.nio.file.Path;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.CreateEventRequest;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventSummaryDTO;
import market.guess.model.event.MechanismType;

public interface CatalogContext {
  Result<LoadResult> loadEvents(Path path);

  Result<List<EventSummaryDTO>> getAllEvents();

  Result<EventDetailDTO> getEvent(String eventKey);

  Result<Void> saveState(Path path);

  Result<LoadResult> restoreState(Path path);

  default Result<EventDetailDTO> createEvent(CreateEventRequest request) {
    if (request == null) {
      return Result.error("Request cannot be null");
    }
    return createEvent(
        request.name(),
        request.description(),
        request.mechanism(),
        request.commissionPercent(),
        request.commissionTiming(),
        request.mmUserName());
  }

  default Result<EventDetailDTO> createEvent(
      String name,
      String description,
      MechanismType mechanism,
      int commissionPercent,
      CommissionTiming commissionTiming,
      String mmUserName) {
    return Result.error("Not implemented");
  }

  Result<EventDetailDTO> openEvent(String eventKey);
}
