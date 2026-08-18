package market.guess.service.catalog.infrastructure.provider.v1;

import java.util.HashSet;
import market.guess.api.Result;
import market.guess.service.catalog.model.v1.GuessMarket;

public final class XMLValidatorV1 {
  private static final int MIN_COMMISSION = 0;
  private static final int MAX_COMMISSION = 90;

  public Result<Void> validate(GuessMarket seed) {

    var seenIds = new HashSet<Integer>();
    var duplicated = new HashSet<Integer>();

    for (var e : seed.getGMEvents().getGMEvent()) {

      if (!seenIds.add(e.getId()) && duplicated.add(e.getId())) {
        return Result.error(
            "DUPLICATE_ID",
            "Event id " + e.getId() + " appears more than once, every event id must be unique.");
      }

      var pct = e.getComision().getValue();
      if (pct < MIN_COMMISSION || pct > MAX_COMMISSION) {
        return Result.error(
            "COMMISSION_OUT_OF_RANGE",
            "Commission is %d%%, it must be between %d%% and %d%%."
                .formatted(pct, MIN_COMMISSION, MAX_COMMISSION));
      }
    }

    return Result.ok();
  }
}
