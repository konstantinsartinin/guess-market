package market.guess.api;

import java.util.List;

public interface GuessMarketContext {
  LoadResultDTO LoadAsync();

  void SaveChangesAsync();

  List<EventSummaryDTO> GetAllEventsAsync();

  void GetEventInfoByIdAsync();

  void CreateEventAsync();

  void UpdateEventAsync();
}
