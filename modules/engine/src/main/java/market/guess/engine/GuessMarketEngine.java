package market.guess.engine;

import market.guess.api.LoadResultDTO;

public interface GuessMarketEngine {
  LoadResultDTO loadEvents();
}
