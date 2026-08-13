package market.guess.api;

import java.util.List;

public record LoadResultDTO(
    boolean success, String source, int eventsLoaded, List<ProblemDTO> issues) {

  public static LoadResultDTO success(String sourceLabel, int eventsLoaded) {
    return new LoadResultDTO(true, sourceLabel, eventsLoaded, List.of());
  }

  public static LoadResultDTO failure(String sourceLabel, List<ProblemDTO> problems) {
    return new LoadResultDTO(false, sourceLabel, 0, List.copyOf(problems));
  }
}
