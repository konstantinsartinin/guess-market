package market.guess.service.catalog.infrastructure.mapper.v2;

import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.service.catalog.infrastructure.mapper.Mapper;
import market.guess.service.catalog.model.v2.GMEvent;
import market.guess.service.catalog.model.v2.GMLMSR;
import market.guess.service.catalog.model.v2.GMOrderBook;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;

public final class EventMapperV2 implements Mapper<GMEvent, Event> {

  @Override
  public Event toDomain(GMEvent source) {
    return toDomain(source, "");
  }

  public Event toDomain(GMEvent source, String marketMaker) {
    var options = getOptions(source);

    return new Event(
        getEventKey(source),
        source.getId(),
        source.getName(),
        source.getDescription(),
        source.getCommission().getValue(),
        getTiming(source.getCommission().getType()),
        getMechanism(source, options.size()),
        EventStatus.DRAFT,
        options,
        marketMaker != null ? marketMaker : "");
  }

  private static String getEventKey(GMEvent event) {
    return String.valueOf(event.getId());
  }

  private static CommissionTiming getTiming(String type) throws IllegalArgumentException {
    return switch (type) {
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
          orderBook.getAllowMint().equalsIgnoreCase("true"),
          orderBook.getInitial(),
          orderBook.getD(),
          optionCount);
    }
    throw new IllegalArgumentException();
  }

  private static List<Market> getOptions(GMEvent x) {
    var ret = new ArrayList<Market>(x.getGMOptions().getGMOption().size());
    for (var i = 0; i < x.getGMOptions().getGMOption().size(); i++) {
      ret.add(new Market(getEventKey(x) + ":" + i, x.getGMOptions().getGMOption().get(i)));
    }
    return ret;
  }
}
