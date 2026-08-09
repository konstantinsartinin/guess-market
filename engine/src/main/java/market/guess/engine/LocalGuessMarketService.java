package market.guess.engine;

import market.guess.api.LoadResultDTO;
import market.guess.engine.provider.GuessMarketContext;

public class LocalGuessMarketService implements GuessMarketEngine {
  private final GuessMarketContext context;

  public LocalGuessMarketService(GuessMarketContext context) {
    super();
    this.context = context;
  }

  @Override
  public LoadResultDTO loadEvents() {
    return context.LoadAsync();
  }
}
