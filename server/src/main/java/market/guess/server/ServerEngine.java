package market.guess.server;

import jakarta.servlet.ServletContext;
import java.nio.file.Path;
import java.time.Clock;
import market.guess.api.AccountContext;
import market.guess.api.CatalogContext;
import market.guess.api.GuessMarketContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;
import market.guess.service.LocalGuessMarketContext;
import market.guess.service.catalog.LocalCatalogContext;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.mapper.v3.EventMapperV3;
import market.guess.service.catalog.infrastructure.provider.Loader;
import market.guess.service.catalog.infrastructure.provider.v3.XMLLoaderV3;
import market.guess.service.catalog.infrastructure.provider.v3.XMLValidatorV3;
import market.guess.service.catalog.infrastructure.repository.EventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.fulfillment.LocalFulfillmentContext;
import market.guess.service.ledger.LedgerContext;
import market.guess.service.ledger.LocalAccountContext;
import market.guess.service.matching.LocalMatchingEngine;
import market.guess.service.risk.LocalRiskEngine;
import market.guess.service.settlement.LocalSettlementContext;

public final class ServerEngine {
  private static final String ATTRIBUTE = ServerEngine.class.getName();

  private final EventRepository events = new InMemoryEventRepository();
  private final UserRepository users = new InMemoryUserRepository();
  private final XMLLoaderV3 uploads;
  private final CatalogContext catalog;
  private final AccountContext accounts;
  private final GuessMarketContext market;

  public ServerEngine(Clock clock) {
    var marketInfra = new MarketContext(events, users);
    var ledger = new LedgerContext(users, clock);

    this.uploads = new XMLLoaderV3(events, new EventMapperV3(), new XMLValidatorV3());
    this.catalog = new LocalCatalogContext(NO_DISK, marketInfra, events);
    this.accounts = new LocalAccountContext(users, ledger);
    this.market =
        new LocalGuessMarketContext(
            marketInfra,
            new LocalRiskEngine(events),
            new LocalMatchingEngine(clock),
            new LocalFulfillmentContext(ledger),
            new LocalSettlementContext(ledger));
  }

  public static void install(ServletContext ctx, ServerEngine engine) {
    ctx.setAttribute(ATTRIBUTE, engine);
  }

  public static ServerEngine from(ServletContext ctx) {
    return (ServerEngine) ctx.getAttribute(ATTRIBUTE);
  }

  public EventRepository events() {
    return events;
  }

  public UserRepository users() {
    return users;
  }

  public XMLLoaderV3 uploads() {
    return uploads;
  }

  public CatalogContext catalog() {
    return catalog;
  }

  public AccountContext accounts() {
    return accounts;
  }

  public GuessMarketContext market() {
    return market;
  }

  private static final Loader NO_DISK =
      new Loader() {
        @Override
        public Result<LoadResult> load(Path path) {
          return Result.error("UNSUPPORTED", "The server only accepts uploaded files.");
        }

        @Override
        public Result<LoadResult> seed(CatalogContext context) {
          return Result.error("UNSUPPORTED", "The server only accepts uploaded files.");
        }
      };
}
