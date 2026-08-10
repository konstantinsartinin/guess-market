package market.guess.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface GuessMarketContext {
  CompletableFuture<LoadResultDTO> LoadAsync();

  void SaveChangesAsync();

  List<EventDTO> GetAllEventsAsync();

  void GetEventInfoByIdAsync();

  void CreateEventAsync();

  void UpdateEventAsync();
}
