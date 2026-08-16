package market.guess.api;

import java.nio.file.Path;
import java.util.List;

public interface CatalogContext {
  Result<LoadResultDTO> loadEvents(Path path);

  Result<List<EventSummaryDTO>> getAllEvents();

  Result<EventDetailDTO> getEvent(String eventKey);
}
