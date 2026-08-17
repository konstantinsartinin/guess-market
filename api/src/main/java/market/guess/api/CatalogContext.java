package market.guess.api;

import java.nio.file.Path;
import java.util.List;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventSummaryDTO;

public interface CatalogContext {
  Result<LoadResult> loadEvents(Path path);

  Result<List<EventSummaryDTO>> getAllEvents();

  Result<EventDetailDTO> getEvent(String eventKey);

  Result<Void> saveState(Path path);

  Result<LoadResult> restoreState(Path path);
}
