package market.guess.engine;

import java.util.concurrent.CompletableFuture;
import market.guess.api.GuessMarketContext;
import market.guess.api.GuessMarketEngine;
import market.guess.api.LoadResultDTO;

public class LocalGuessMarketService implements GuessMarketEngine {
  private final GuessMarketContext context;

  public LocalGuessMarketService(GuessMarketContext context) {
    super();
    this.context = context;
  }

  @Override
  public CompletableFuture<LoadResultDTO> loadEvents() {
    return context.LoadAsync();
  }
}
