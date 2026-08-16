package market.guess.api;

import java.nio.file.Path;
import java.util.List;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventSummaryDTO;

public interface CatalogContext {
  Result<LoadResultDTO> loadEvents(Path path);

  Result<List<EventSummaryDTO>> getAllEvents();

  Result<EventDetailDTO> getEvent(String eventKey);

  Result<Void> saveState(Path path);

  Result<LoadResultDTO> restoreState(Path path);
}
