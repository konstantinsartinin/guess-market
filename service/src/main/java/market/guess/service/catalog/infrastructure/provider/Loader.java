package market.guess.service.catalog.infrastructure.provider;

import java.nio.file.Path;
import market.guess.api.CatalogContext;
import market.guess.api.LoadResult;
import market.guess.api.Result;

public interface Loader {
  Result<LoadResult> seed(CatalogContext context);

  Result<LoadResult> load(Path path);
}
