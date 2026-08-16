package market.guess.service.infrastructure.provider;

import java.nio.file.Path;
import market.guess.api.LoadResultDTO;
import market.guess.api.Result;

public interface Loader {
  Result<LoadResultDTO> load(Path path);
}
