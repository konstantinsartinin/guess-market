package market.guess.service.catalog;

import java.nio.file.Path;
import java.util.List;
import market.guess.api.CatalogContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventSummaryDTO;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.domain.Event;

public final class LocalCatalogContext implements CatalogContext {
  private final MarketContext context;
  private final Loader provider;
  private final EventRepository events;

  public LocalCatalogContext(Loader provider, MarketContext context, EventRepository events) {
    super();
    this.provider = provider;
    this.context = context;
    this.events = events;
  }

  @Override
  public Result<LoadResult> loadEvents(Path path) {
    return provider.load(path);
  }

  @Override
  public Result<List<EventSummaryDTO>> getAllEvents() {
    return Result.ok(events.getAll().stream().map(Event::toEventSummary).toList());
  }

  @Override
  public Result<EventDetailDTO> getEvent(String eventKey) {
    var optional = events.get(eventKey);

    if (optional.isEmpty()) return Result.error("Unable to find event.");
    var event = optional.get();

    return Result.ok(
        new EventDetailDTO(
            event.toEventSummary(),
            event.toMarketState(),
            event.getHistory(),
            event.getWinningOptionName()));
  }

  @Override
  public Result<Void> saveState(Path path) {
    try {
      context.save(path);
    } catch (Exception e) {
      return Result.error("Failed to save.", e.getMessage());
    }
    return Result.ok();
  }

  @Override
  public Result<LoadResult> restoreState(Path path) {
    try {
      context.load(path);
    } catch (Exception e) {
      return Result.error("Failed to load.", e.getMessage());
    }
    return Result.ok(new LoadResult(path.toString(), context.getEvents().getAll().size()));
  }
}
