package market.guess.service.catalog;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import market.guess.api.CatalogContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.CreateEventRequest;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventStatus;
import market.guess.model.event.EventSummaryDTO;
import market.guess.model.event.MechanismType;
import market.guess.model.ledger.LedgerType;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.User;
import market.guess.service.ledger.LedgerEntry;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;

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
    if (path == null) {
      return Result.error("INVALID_PATH", "File path cannot be null.");
    }
    if (!Files.isRegularFile(path)) {
      return Result.error("FILE_NOT_FOUND", "No such file: " + path);
    }
    if (path.getFileName() == null
        || !path.getFileName().toString().toLowerCase().endsWith(".xml")) {
      return Result.error("NOT_XML", "The file must have a .xml extension.");
    }

    try (var stream = Files.newInputStream(path)) {
      return provider.load(stream, path.toString(), null);
    } catch (IOException e) {
      return Result.error("UNREADABLE", "The file could not be read: " + e.getMessage());
    }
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

    return Result.ok(event.toEventDetail());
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

  @Override
  public Result<EventDetailDTO> openEvent(String eventKey) {
    var optional = events.get(eventKey);
    if (optional.isEmpty()) {
      return Result.error("Unable to find event.");
    }
    var event = optional.get();
    if (event.getState() != EventStatus.DRAFT) {
      return Result.error("Event is not in DRAFT status.");
    }
    var mmName = event.getMarketMaker();
    var mmOpt =
        (mmName != null && !mmName.isEmpty())
            ? context.getUsers().get(mmName)
            : Optional.<User>empty();

    if (mmOpt.isPresent()) {
      var mm = mmOpt.get();
      BigDecimal required = BigDecimal.ZERO;
      if (event.getMechanism() instanceof LmsrTradingMechanism lmsr) {
        required = lmsr.maxLoss();
      } else if (event.getMechanism() instanceof OrderBookTradingMechanism ob) {
        required = BigDecimal.valueOf((long) ob.getInitialCollateral() * ob.getD());
      }
      if (mm.getLedger().getBalance().compareTo(required) < 0) {
        return Result.error("Market maker has insufficient funds to open event.");
      }
      if (required.signum() > 0) {
        mm.getLedger()
            .record(
                new LedgerEntry(
                    0,
                    Instant.now(),
                    LedgerType.SUBSIDY,
                    required.negate(),
                    mm.getLedger().getBalance().subtract(required),
                    "Market maker subsidy for event #" + event.getDisplayId()));
        event
            .getLedger()
            .record(
                new LedgerEntry(
                    0,
                    Instant.now(),
                    LedgerType.SUBSIDY,
                    required,
                    event.getLedger().getBalance().add(required),
                    "Market maker subsidy (max loss)"));
        event.addCashFlow(mmName, required.negate());
      }
    }
    event.setState(EventStatus.ACTIVE);
    return getEvent(eventKey);
  }

  @Override
  public Result<EventDetailDTO> createEvent(CreateEventRequest request) {
    if (request == null || request.name() == null || request.name().isBlank()) {
      return Result.error("Event name cannot be empty.");
    }
    int newId = events.getAll().stream().mapToInt(Event::getDisplayId).max().orElse(0) + 1;
    String key = String.valueOf(newId);
    var optionsList =
        request.options() != null && !request.options().isEmpty()
            ? request.options()
            : List.of("YES", "NO");
    var markets = new ArrayList<Market>();
    for (int i = 0; i < optionsList.size(); i++) {
      markets.add(new Market(key + ":" + i, optionsList.get(i)));
    }
    TradingMechanism mechanism;
    if (request.mechanism() == MechanismType.LMSR) {
      int b = request.liquidityB() != null ? request.liquidityB() : 100;
      mechanism = new LmsrTradingMechanism(b, markets.size());
    } else {
      int d = request.baseValueD() != null ? request.baseValueD().intValue() : 1;
      mechanism = new OrderBookTradingMechanism(request.allowMinting(), 100, d, markets.size());
    }
    var event =
        new Event(
            key,
            newId,
            request.name(),
            request.description() != null ? request.description() : "",
            request.commissionPercent(),
            request.commissionTiming() != null
                ? request.commissionTiming()
                : CommissionTiming.ON_PURCHASE,
            mechanism,
            EventStatus.DRAFT,
            markets,
            request.mmUserName() != null ? request.mmUserName() : "");
    events.add(event);
    return getEvent(key);
  }
}
