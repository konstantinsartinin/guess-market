package market.guess.service.catalog.infrastructure.provider;

import java.io.InputStream;
import market.guess.api.LoadResult;
import market.guess.api.Result;

public interface Loader {
  Result<LoadResult> load(InputStream in, String source, String owner);
}
