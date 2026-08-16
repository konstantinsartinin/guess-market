package market.guess.service;

import java.nio.file.Path;
import java.util.List;
import market.guess.api.CatalogContext;
import market.guess.api.EventDetailDTO;
import market.guess.api.EventSummaryDTO;
import market.guess.api.LoadResultDTO;
import market.guess.api.Result;
import market.guess.service.domain.Event;
import market.guess.service.infrastructure.MarketContext;
import market.guess.service.infrastructure.provider.Loader;

public final class LocalCatalogContext implements CatalogContext {

  private final MarketContext context;
  private final Loader provider;

  public LocalCatalogContext(Loader provider, MarketContext context) {
    super();
    this.provider = provider;
    this.context = context;
  }

  @Override
  public Result<LoadResultDTO> loadEvents(Path path) {
    return Result.ok(provider.load(path));
  }

  @Override
  public Result<List<EventSummaryDTO>> getAllEvents() {
    return Result.ok(context.getEvents().getAll().stream().map(Event::toEventSummary).toList());
  }

  @Override
  public Result<EventDetailDTO> getEvent(String eventKey) {
    var optional = context.getEvents().get(eventKey);

    if (optional.isEmpty()) return Result.error("Unable to find event.");
    var event = optional.get();

    return Result.ok(
        new EventDetailDTO(event.toEventSummary(), event.toMarketState(), event.getHistory(), ""));
  }
}
