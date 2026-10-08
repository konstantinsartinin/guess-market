package market.guess.service.catalog.infrastructure.mapper.v3;

import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.model.v3.GMEvent;
import market.guess.service.catalog.model.v3.GMLMSR;
import market.guess.service.catalog.model.v3.GMOrderBook;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;

public final class EventMapperV3 {

  public Event toDomain(GMEvent source, int displayId, String marketMaker) {
    var key = source.getName().trim();
    return new Event(
        key,
        displayId,
        key,
        source.getDescription(),
        source.getCommission().getValue(),
        getTiming(source.getCommission().getType()),
        getMechanism(source, source.getGMOptions().getGMOption().size()),
        EventStatus.DRAFT,
        getOptions(key, source.getGMOptions().getGMOption()),
        marketMaker);
  }

  private static CommissionTiming getTiming(String type) {
    return switch (type.toLowerCase().trim()) {
      case "on-close" -> CommissionTiming.ON_CLOSE;
      case "on-purchase" -> CommissionTiming.ON_PURCHASE;
      default -> throw new IllegalArgumentException("Unknown commission type: " + type);
    };
  }

  private static TradingMechanism getMechanism(GMEvent source, int optionCount) {
    if (source.getGMMethod().getGMLMSR() instanceof GMLMSR lmsr) {
      return new LmsrTradingMechanism(lmsr.getB(), optionCount);
    }
    if (source.getGMMethod().getGMOrderBook() instanceof GMOrderBook orderBook) {
      return new OrderBookTradingMechanism(
          "true".equalsIgnoreCase(orderBook.getAllowMint()),
          orderBook.getInitial(),
          orderBook.getD(),
          optionCount);
    }
    throw new IllegalArgumentException("Unknown trading method for event: " + source.getName());
  }

  private static List<Market> getOptions(String key, List<String> raw) {
    var ret = new ArrayList<Market>(raw.size());
    for (var i = 0; i < raw.size(); i++) {
      ret.add(new Market(key + ":" + i, raw.get(i).trim()));
    }
    return ret;
  }
}
