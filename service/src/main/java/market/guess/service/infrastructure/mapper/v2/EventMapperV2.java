package market.guess.service.infrastructure.mapper.v2;

import java.util.ArrayList;
import java.util.List;
import market.guess.api.CommissionTiming;
import market.guess.api.EventStatus;
import market.guess.service.domain.Event;
import market.guess.service.domain.Option;
import market.guess.service.infrastructure.mapper.Mapper;
import market.guess.service.mechanism.LmsrTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.TradingMechanism;
import market.guess.service.model.v2.GMEvent;
import market.guess.service.model.v2.GMLMSR;
import market.guess.service.model.v2.GMOrderBook;

public final class EventMapperV2 implements Mapper<GMEvent, Event> {

  @Override
  public Event toDomain(GMEvent source) {
    return new Event(
        getEventKey(source),
        source.getId(),
        source.getName(),
        source.getDescription(),
        source.getCommission().getValue(),
        getTiming(source.getCommission().getType()),
        getMechanism(source),
        EventStatus.NOT_STARTED,
        getOptions(source),
        "");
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

  private static TradingMechanism getMechanism(GMEvent source) {
    if (source.getGMMethod().getGMLMSR() instanceof GMLMSR lmsr) {
      return new LmsrTradingMechanism(lmsr.getB());
    }
    if (source.getGMMethod().getGMOrderBook() instanceof GMOrderBook orderBook) {
      return new OrderBookTradingMechanism(
          orderBook.getAllowMint().equalsIgnoreCase("true"),
          orderBook.getInitial(),
          orderBook.getD());
    }
    throw new IllegalArgumentException();
  }

  private static List<Option> getOptions(GMEvent x) {
    var ret = new ArrayList<Option>(x.getGMOptions().getGMOption().size());
    for (var i = 0; i < x.getGMOptions().getGMOption().size(); i++) {
      ret.add(new Option(getEventKey(x) + ":" + i, x.getGMOptions().getGMOption().get(i)));
    }
    return ret;
  }
}
