package market.guess.service.infrastructure.provider;

import java.nio.file.Path;
import market.guess.api.LoadResultDTO;

public interface Loader {
  LoadResultDTO load(Path path);
}
