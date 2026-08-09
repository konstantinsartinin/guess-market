package market.guess.engine.provider;

import market.guess.api.LoadResultDTO;

public interface GuessMarketContext {
  LoadResultDTO LoadAsync();

  void SaveChangesAsync();

  void GetAllEventsAsync();

  void GetEventInfoByIdAsync();

  void CreateEventAsync();

  void UpdateEventAsync();
}
