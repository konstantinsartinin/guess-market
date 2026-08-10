package market.guess.api;

import java.util.concurrent.CompletableFuture;

public interface GuessMarketEngine {
  CompletableFuture<LoadResultDTO> loadEvents();
}
